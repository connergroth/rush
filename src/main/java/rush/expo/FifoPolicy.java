package rush.expo;

import rush.tickets.Ticket;

public class FifoPolicy extends ExpoPolicy {
    @Override
    protected int score(Ticket ticket) {
        return ticket.arrivalTick();
    }
}
