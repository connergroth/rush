package rush.expo;

import rush.tickets.Ticket;

import java.util.List;

// The ticket with the lowest score fires. Each policy only decides how a ticket is scored.
public abstract class ExpoPolicy implements IExpoPolicy {
    @Override
    public final Ticket chooseNextTicket(List<Ticket> rail) {
        Ticket next = rail.get(0);
        for (Ticket ticket : rail) {
            if (isBetter(ticket, next)) {
                next = ticket;
            }
        }
        return next;
    }

    protected abstract int score(Ticket ticket);

    private boolean isBetter(Ticket ticket, Ticket best) {
        if (score(ticket) != score(best)) {
            return score(ticket) < score(best);
        }
        return ticket.arrivedBefore(best);
    }
}
