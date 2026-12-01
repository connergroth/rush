package rush.expo;

import org.junit.jupiter.api.Test;
import rush.menu.MenuItem;
import rush.menu.StationType;
import rush.tickets.Ticket;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CourseSyncPolicyTest {
    private static final MenuItem RIBEYE = new MenuItem("Ribeye", StationType.GRILL, 9);
    private static final MenuItem RISOTTO = new MenuItem("Risotto", StationType.SAUTE, 8);
    private static final MenuItem SALAD = new MenuItem("Salad", StationType.COLD, 2);
    private final IExpoPolicy policy = new CourseSyncPolicy();

    @Test
    void picksTheTicketWhoseItemsFinishClosestTogether() {
        Ticket steakAndSalad = new Ticket(1, 10, 0, List.of(RIBEYE, SALAD));
        Ticket steakAndRisotto = new Ticket(2, 11, 1, List.of(RIBEYE, RISOTTO));

        assertEquals(steakAndRisotto, policy.chooseNextTicket(List.of(steakAndSalad, steakAndRisotto)));
    }

    @Test
    void tieGoesToTheEarlierArrival() {
        Ticket later = new Ticket(1, 10, 3, List.of(RIBEYE));
        Ticket earlier = new Ticket(2, 11, 1, List.of(SALAD));

        assertEquals(earlier, policy.chooseNextTicket(List.of(later, earlier)));
    }
}
