# Rush

Team Polymorphs (Conner Groth, Shaan Chauhan), CSCI 4448 semester project.

Rush simulates a dinner rush in a restaurant kitchen in the terminal. Orders come in on a tick clock, each item on a ticket goes to a station (grill, fry, saute or cold), and an expediter policy decides which ticket gets fired next. We run the same rush under each policy and compare the average ticket time, how many tables got served, and how long finished food sits at the pass waiting on the rest of the table.

It's Java 25 with Gradle, Gson to read the scenario JSON, JUnit 5 and Cucumber for tests, JaCoCo for coverage and logback for output.

## Running it

```
./gradlew run --args="shortest"
./gradlew test
./gradlew test jacocoTestReport
```

The policy can be `fifo`, `shortest` or `coursesync`, and it uses fifo if you don't pass one. Every run writes its events to `runs/<policy>-run.txt`. The coverage report is in `build/reports/jacoco/test/html/index.html`, there are 55 tests and method coverage is 100% for the model code and 94% overall (the only methods not covered are in `Rush`).

On the Friday rush scenario fifo averages 7.25 ticks and shortest and coursesync both average 7.58. Those two end up making the same choices on this scenario, but the unit tests and the Cucumber feature have ticket mixes where they pick differently.

## Patterns

Strategy is `IExpoPolicy`, which has one method that picks the next ticket. `FifoPolicy`, `ShortestPrepPolicy` and `CourseSyncPolicy` are the three strategies. `Rush` reads the policy name from the command line, `ExpoPolicyFactory` turns it into the policy and it gets passed into the kitchen, so adding a new policy is just adding a class and the kitchen doesn't change. It works the same way as `IStrategy` in Polymorphia, the kitchen only knows about the interface.

Observer is `KitchenEventBus`. The kitchen and stations post events to it, and `TextViewObserver` and `MetricsObserver` subscribe either to everything (`ALL`) or just the event types they care about. `Rush` attaches two text views, one on the screen that only gets four event types and one on the run log file that gets all of them. It's our HW8 `EventBus` without the Singleton, so the bus gets created in `Rush` and passed in.

Builder is `Kitchen.getNewBuilder()`. You add the clock, policy, event bus, stations and tickets, then `build()` throws if something is missing or if an item doesn't have a station that can cook it. We based it on `Maze.Builder`.

Factory is `TicketFactory`. It takes the `Menu`, looks up each item name from the scenario and gives the tickets numbers in order, so nothing else makes tickets by hand. It's set up the same way as `ArtifactFactory`. `ExpoPolicyFactory` is the other one, it turns a policy name into the policy so `Rush` and the Cucumber steps don't each need their own switch.

Template Method is `Station.tick`. It's final and always goes cook, finish, then start the next items, and each station subclass only fills in `capacity()`. `SauteStation` also overrides `cookTime()` because the pans cook slower when it's crowded. We used it for the policies too, `ExpoPolicy.chooseNextTicket` is final and fires the ticket with the lowest score, ties go to whoever came in first, and each policy only fills in `score()`. Fifo scores by arrival tick, shortest by its slowest item and coursesync by the gap between its slowest and quickest item.

## Dependency injection

`Kitchen` gets its stations, `IClock`, `IExpoPolicy` and `IKitchenSubject` through `Kitchen.Builder` and never creates any of them itself. The stations get the event bus the same way, `TextViewObserver` gets a `PrintStream`, which is either the screen or the run log file. `Rush` is the only place that creates any of these, which is why the tests can just pass in a `FixedClock` and a `RecordingObserver` and check exactly what happened.

## Saved data

The menu and the rush scenario load from JSON in `src/main/resources/scenarios/`. The run log `TextViewObserver` writes one line per event to `runs/<policy>-run.txt`, and we committed a log for each policy.
