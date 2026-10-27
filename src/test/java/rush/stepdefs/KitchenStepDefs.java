package rush.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import rush.clock.FixedClock;
import rush.expo.ExpoPolicyFactory;
import rush.expo.IExpoPolicy;
import rush.kitchen.Kitchen;
import rush.menu.Menu;
import rush.menu.MenuItem;
import rush.menu.StationType;
import rush.observers.EventType;
import rush.observers.KitchenEventBus;
import rush.observers.RecordingObserver;
import rush.stations.ColdStation;
import rush.stations.FryStation;
import rush.stations.GrillStation;
import rush.stations.SauteStation;
import rush.tickets.Ticket;
import rush.tickets.TicketFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class KitchenStepDefs {
    private static final int MAX_TICKS = 100;

    private final TicketFactory ticketFactory = new TicketFactory(new Menu(List.of(
            new MenuItem("Steak", StationType.GRILL, 5),
            new MenuItem("Fries", StationType.FRY, 3),
            new MenuItem("Scampi", StationType.SAUTE, 6),
            new MenuItem("Salad", StationType.COLD, 2))));
    private final KitchenEventBus bus = new KitchenEventBus();
    private final RecordingObserver recorder = new RecordingObserver();
    private final List<Ticket> tickets = new ArrayList<>();
    private IExpoPolicy policy;
    private Kitchen kitchen;

    @Given("a kitchen using the {word} policy")
    public void aKitchenUsingThePolicy(String policyName) {
        policy = new ExpoPolicyFactory().createPolicy(policyName);
    }

    @Given("these tickets:")
    public void theseTickets(List<Map<String, String>> rows) {
        for (Map<String, String> row : rows) {
            List<String> items = new ArrayList<>();
            for (String item : row.get("items").split(",")) {
                items.add(item.trim());
            }
            tickets.add(ticketFactory.createTicket(
                    Integer.parseInt(row.get("table")), Integer.parseInt(row.get("arrival")), items));
        }
    }

    @When("the kitchen runs until done")
    public void theKitchenRunsUntilDone() {
        bus.attach(recorder, List.of(EventType.TICKET_FIRED));
        kitchen = Kitchen.getNewBuilder()
                .withClock(new FixedClock(0))
                .withPolicy(policy)
                .withEventBus(bus)
                .addStation(new GrillStation(bus))
                .addStation(new FryStation(bus))
                .addStation(new SauteStation(bus))
                .addStation(new ColdStation(bus))
                .addTickets(tickets)
                .build();
        kitchen.runUntilDone(MAX_TICKS);
    }

    @Then("ticket {int} is fired first")
    public void ticketIsFiredFirst(int id) {
        String firstFired = recorder.messages().get(0);
        assertTrue(firstFired.contains("#" + id + " "), firstFired);
    }

    @Then("every ticket is served")
    public void everyTicketIsServed() {
        assertTrue(kitchen.allServed());
    }
}
