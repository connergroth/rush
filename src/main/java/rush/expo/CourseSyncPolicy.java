package rush.expo;

import rush.tickets.Ticket;

// Fires the ticket whose items have the closest prep times, so its plates should be ready at about the same time.
public class CourseSyncPolicy extends ExpoPolicy {
    @Override
    protected int score(Ticket ticket) {
        return ticket.prepSpread();
    }
}
