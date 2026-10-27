package rush.tickets;

import org.junit.jupiter.api.Test;
import rush.menu.MenuItem;
import rush.menu.StationType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TicketTest {
    private static final MenuItem SALAD = new MenuItem("Salad", StationType.COLD, 2);
    private static final MenuItem SALMON = new MenuItem("Salmon", StationType.GRILL, 5);

    @Test
    void notCompleteUntilEveryItemIsDone() {
        Ticket ticket = new Ticket(1, 4, 1, List.of(SALAD, SALMON));
        assertFalse(ticket.isComplete());

        ticket.items().get(0).markDone(3);
        assertFalse(ticket.isComplete());
        assertThrows(IllegalStateException.class, () -> ticket.markServed(3));

        ticket.items().get(1).markDone(6);
        assertTrue(ticket.isComplete());
    }

    @Test
    void ticketTimeAndWaitAtPassAfterServing() {
        Ticket ticket = new Ticket(1, 4, 1, List.of(SALAD, SALMON));
        ticket.items().get(0).markDone(3);
        ticket.items().get(1).markDone(6);

        ticket.markServed(6);

        assertTrue(ticket.isServed());
        assertEquals(5, ticket.ticketTime());
        // the salad sat at the pass from tick 3 until the salmon caught up at tick 6
        assertEquals(3, ticket.waitAtPass());
    }

    @Test
    void prepTimesAndPrepSpreadComeFromTheItems() {
        Ticket ticket = new Ticket(1, 4, 0, List.of(SALAD, SALMON));

        assertEquals(2, ticket.shortestPrep());
        assertEquals(5, ticket.longestPrep());
        assertEquals(3, ticket.prepSpread());
    }

    @Test
    void arrivedBeforeUsesArrivalThenId() {
        Ticket first = new Ticket(1, 4, 2, List.of(SALAD));
        Ticket second = new Ticket(2, 5, 2, List.of(SALAD));
        Ticket earliest = new Ticket(3, 6, 0, List.of(SALAD));

        assertTrue(first.arrivedBefore(second));
        assertFalse(second.arrivedBefore(first));
        assertTrue(earliest.arrivedBefore(first));
    }

    @Test
    void ticketWithNoItemsIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Ticket(1, 4, 0, List.of()));
    }

    @Test
    void itemsCannotBeChangedFromOutside() {
        Ticket ticket = new Ticket(1, 4, 0, List.of(SALAD));
        assertThrows(UnsupportedOperationException.class, () -> ticket.items().clear());
    }

    @Test
    void describesItselfAndItsItemsByNumberAndTable() {
        Ticket ticket = new Ticket(7, 4, 0, List.of(SALAD));

        assertEquals("#7 (table 4)", ticket.toString());
        assertEquals("Salad for #7", ticket.items().get(0).toString());
    }

    @Test
    void hasArrivedOnceTheClockReachesItsArrivalTick() {
        Ticket ticket = new Ticket(1, 4, 3, List.of(SALAD));
        assertFalse(ticket.hasArrivedBy(2));
        assertTrue(ticket.hasArrivedBy(3));
    }
}
