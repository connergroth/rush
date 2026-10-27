package rush.expo;

import rush.tickets.Ticket;

// Fires the ticket whose slowest item is quickest, so small orders don't wait behind big ones.
public class ShortestPrepPolicy extends ExpoPolicy {
    @Override
    protected int score(Ticket ticket) {
        return ticket.longestPrep();
    }
}
