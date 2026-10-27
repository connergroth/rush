package rush.kitchen;

import org.junit.jupiter.api.Test;
import rush.clock.FixedClock;
import rush.expo.FifoPolicy;
import rush.menu.Menu;
import rush.menu.MenuItem;
import rush.menu.StationType;
import rush.observers.KitchenEventBus;
import rush.stations.GrillStation;
import rush.tickets.TicketFactory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class KitchenBuilderTest {
    private final KitchenEventBus bus = new KitchenEventBus();
    private final TicketFactory ticketFactory = new TicketFactory(new Menu(List.of(
            new MenuItem("Burger", StationType.GRILL, 6),
            new MenuItem("Scampi", StationType.SAUTE, 6))));

    private Kitchen.Builder completeBuilder() {
        return Kitchen.getNewBuilder()
                .withClock(new FixedClock(0))
                .withPolicy(new FifoPolicy())
                .withEventBus(bus)
                .addStation(new GrillStation(bus))
                .addTickets(List.of(ticketFactory.createTicket(1, 0, List.of("Burger"))));
    }

    private static void assertRejected(Kitchen.Builder builder, String missing) {
        IllegalStateException error = assertThrows(IllegalStateException.class, builder::build);
        assertTrue(error.getMessage().contains(missing), error.getMessage());
    }

    @Test
    void buildsWhenEveryPieceIsThere() {
        assertNotNull(completeBuilder().build());
    }

    @Test
    void missingClockIsRejected() {
        assertRejected(completeBuilder().withClock(null), "clock");
    }

    @Test
    void missingPolicyIsRejected() {
        assertRejected(completeBuilder().withPolicy(null), "policy");
    }

    @Test
    void missingEventBusIsRejected() {
        assertRejected(completeBuilder().withEventBus(null), "event bus");
    }

    @Test
    void kitchenWithNoStationsIsRejected() {
        Kitchen.Builder builder = Kitchen.getNewBuilder()
                .withClock(new FixedClock(0))
                .withPolicy(new FifoPolicy())
                .withEventBus(bus);

        assertRejected(builder, "station");
    }

    @Test
    void ticketItemWithNoStationIsRejected() {
        Kitchen.Builder builder = completeBuilder()
                .addTickets(List.of(ticketFactory.createTicket(2, 0, List.of("Burger", "Scampi"))));

        assertRejected(builder, "SAUTE");
    }
}
