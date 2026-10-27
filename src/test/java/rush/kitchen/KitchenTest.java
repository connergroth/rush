package rush.kitchen;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rush.clock.FixedClock;
import rush.expo.FifoPolicy;
import rush.expo.IExpoPolicy;
import rush.expo.ShortestPrepPolicy;
import rush.menu.Menu;
import rush.menu.MenuItem;
import rush.menu.StationType;
import rush.observers.EventType;
import rush.observers.KitchenEventBus;
import rush.observers.RecordingObserver;
import rush.stations.ColdStation;
import rush.stations.GrillStation;
import rush.tickets.Ticket;
import rush.tickets.TicketFactory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class KitchenTest {
    private static final Menu MENU = new Menu(List.of(
            new MenuItem("Steak", StationType.GRILL, 5),
            new MenuItem("Salad", StationType.COLD, 2)));

    private final KitchenEventBus bus = new KitchenEventBus();
    private final RecordingObserver observer = new RecordingObserver();
    private Ticket steak;
    private Ticket salad;

    // Ticket #1 (a steak) and ticket #2 (a salad) both arrive at tick 0.
    @BeforeEach
    void setUp() {
        TicketFactory ticketFactory = new TicketFactory(MENU);
        steak = ticketFactory.createTicket(1, 0, List.of("Steak"));
        salad = ticketFactory.createTicket(2, 0, List.of("Salad"));
        bus.attach(observer);
    }

    private Kitchen kitchenStartingAt(int startTick, IExpoPolicy policy) {
        return Kitchen.getNewBuilder()
                .withClock(new FixedClock(startTick))
                .withPolicy(policy)
                .withEventBus(bus)
                .addStation(new GrillStation(bus))
                .addStation(new ColdStation(bus))
                .addTickets(List.of(steak, salad))
                .build();
    }

    @Test
    void fifoServesBothTicketsEndToEnd() {
        Kitchen kitchen = kitchenStartingAt(0, new FifoPolicy());

        kitchen.runUntilDone(20);

        assertTrue(kitchen.allServed());
        assertEquals(List.of("[t=0] #1 (table 1)", "[t=1] #2 (table 2)"), observer.messagesOf(EventType.TICKET_FIRED));
        assertEquals(5, steak.ticketTime());
        assertEquals(3, salad.ticketTime());
        assertEquals(2, observer.count(EventType.TICKET_SERVED));
    }

    @Test
    void metricsSummariseTheServedTickets() {
        Kitchen kitchen = kitchenStartingAt(0, new FifoPolicy());

        kitchen.runUntilDone(20);

        assertEquals("Tables served: 2, average ticket time: 4.00 ticks, "
                + "average wait at the pass: 0.00 ticks, max wait at the pass: 0 ticks", kitchen.metrics().toString());
    }

    @Test
    void shortestPrepFiresTheSaladFirst() {
        Kitchen kitchen = kitchenStartingAt(0, new ShortestPrepPolicy());

        kitchen.runUntilDone(20);

        assertEquals(List.of("[t=0] #2 (table 2)", "[t=1] #1 (table 1)"), observer.messagesOf(EventType.TICKET_FIRED));
        assertEquals(2, salad.ticketTime());
        assertEquals(6, steak.ticketTime());
    }

    @Test
    void stopsAtTheTickLimitEvenIfTicketsAreLeft() {
        Kitchen kitchen = kitchenStartingAt(0, new FifoPolicy());

        kitchen.runUntilDone(2);

        assertFalse(kitchen.allServed());
        assertEquals(2, observer.count(EventType.TICK_COMPLETED));
        assertEquals("Tables served: 0, average ticket time: 0.00 ticks, "
                + "average wait at the pass: 0.00 ticks, max wait at the pass: 0 ticks", kitchen.metrics().toString());
    }

    @Test
    void ticketsArriveOnTheClocksTimeNotFromZero() {
        Kitchen kitchen = kitchenStartingAt(10, new FifoPolicy());

        kitchen.tick();

        assertEquals(List.of("[t=10] #1 (table 1)", "[t=10] #2 (table 2)", "[t=10] #1 (table 1)", "[t=10]"),
                observer.messages());
    }
}
