package rush.expo;

import org.junit.jupiter.api.Test;
import rush.menu.MenuItem;
import rush.menu.StationType;
import rush.tickets.Ticket;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FifoPolicyTest {
    private static final MenuItem BURGER = new MenuItem("Burger", StationType.GRILL, 6);
    private final IExpoPolicy policy = new FifoPolicy();

    @Test
    void picksTheEarliestArrival() {
        Ticket late = new Ticket(1, 10, 5, List.of(BURGER));
        Ticket early = new Ticket(2, 11, 1, List.of(BURGER));
        Ticket middle = new Ticket(3, 12, 3, List.of(BURGER));

        assertEquals(early, policy.chooseNextTicket(List.of(late, early, middle)));
    }

    @Test
    void sameArrivalGoesToTheLowerId() {
        Ticket second = new Ticket(2, 10, 0, List.of(BURGER));
        Ticket first = new Ticket(1, 11, 0, List.of(BURGER));

        assertEquals(first, policy.chooseNextTicket(List.of(second, first)));
    }

    @Test
    void onlyTicketOnTheRailIsChosen() {
        Ticket only = new Ticket(1, 10, 0, List.of(BURGER));

        assertEquals(only, policy.chooseNextTicket(List.of(only)));
    }
}
