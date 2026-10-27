package rush.expo;

import rush.tickets.Ticket;

import java.util.List;

public interface IExpoPolicy {
    // The kitchen only asks when there is at least one ticket on the rail.
    Ticket chooseNextTicket(List<Ticket> rail);
}
