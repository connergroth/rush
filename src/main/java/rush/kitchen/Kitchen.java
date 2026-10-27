package rush.kitchen;

import rush.clock.IClock;
import rush.clock.TickLabel;
import rush.expo.IExpoPolicy;
import rush.menu.StationType;
import rush.observers.EventType;
import rush.observers.IKitchenSubject;
import rush.stations.Station;
import rush.tickets.OrderItem;
import rush.tickets.Ticket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Kitchen {
    private final IClock clock;
    private final IExpoPolicy policy;
    private final IKitchenSubject bus;
    private final Map<StationType, Station> stations;
    private final List<Ticket> tickets;
    private final List<Ticket> incoming;
    private final List<Ticket> rail = new ArrayList<>();
    private final List<Ticket> cooking = new ArrayList<>();

    private Kitchen(IClock clock, IExpoPolicy policy, IKitchenSubject bus,
                    Map<StationType, Station> stations, List<Ticket> tickets) {
        this.clock = clock;
        this.policy = policy;
        this.bus = bus;
        this.stations = new EnumMap<>(stations);
        this.tickets = List.copyOf(tickets);
        this.incoming = new ArrayList<>(tickets);
    }

    public static Builder getNewBuilder() {
        return new Builder();
    }

    public void tick() {
        int now = clock.currentTick();
        takeArrivals(now);
        fireNextTicket(now);
        for (Station station : stations.values()) {
            station.tick(now);
        }
        serveCompleteTickets(now);
        bus.postEvent(EventType.TICK_COMPLETED, TickLabel.of(now));
        clock.advance();
    }

    public void runUntilDone(int maxTicks) {
        for (int ticks = 0; ticks < maxTicks && !allServed(); ticks++) {
            tick();
        }
    }

    public boolean allServed() {
        for (Ticket ticket : tickets) {
            if (!ticket.isServed()) {
                return false;
            }
        }
        return true;
    }

    public RunMetrics metrics() {
        Set<Integer> tables = new HashSet<>();
        int servedCount = 0;
        int totalTicketTime = 0;
        int totalWait = 0;
        int maxWait = 0;
        for (Ticket ticket : tickets) {
            if (ticket.isServed()) {
                tables.add(ticket.table());
                servedCount++;
                totalTicketTime += ticket.ticketTime();
                totalWait += ticket.waitAtPass();
                maxWait = Math.max(maxWait, ticket.waitAtPass());
            }
        }
        return new RunMetrics(tables.size(), average(totalTicketTime, servedCount),
                average(totalWait, servedCount), maxWait);
    }

    private static double average(int total, int count) {
        if (count == 0) {
            return 0;
        }
        return (double) total / count;
    }

    private void takeArrivals(int now) {
        Iterator<Ticket> waiting = incoming.iterator();
        while (waiting.hasNext()) {
            Ticket ticket = waiting.next();
            if (ticket.hasArrivedBy(now)) {
                waiting.remove();
                rail.add(ticket);
                bus.postEvent(EventType.TICKET_ARRIVED, TickLabel.of(now, ticket.toString()));
            }
        }
    }

    // Only one ticket fires per tick, since the expediter is one person.
    private void fireNextTicket(int now) {
        if (rail.isEmpty()) {
            return;
        }
        Ticket ticket = policy.chooseNextTicket(Collections.unmodifiableList(rail));
        for (OrderItem item : ticket.items()) {
            stations.get(item.station()).enqueue(item);
        }
        rail.remove(ticket);
        cooking.add(ticket);
        bus.postEvent(EventType.TICKET_FIRED, TickLabel.of(now, ticket.toString()));
    }

    private void serveCompleteTickets(int now) {
        Iterator<Ticket> waiting = cooking.iterator();
        while (waiting.hasNext()) {
            Ticket ticket = waiting.next();
            if (ticket.isComplete()) {
                waiting.remove();
                ticket.markServed(now);
                bus.postEvent(EventType.TICKET_SERVED,
                        TickLabel.of(now, ticket + " in " + ticket.ticketTime() + " ticks"));
            }
        }
    }

    public static class Builder {
        private IClock clock;
        private IExpoPolicy policy;
        private IKitchenSubject bus;
        private final Map<StationType, Station> stations = new EnumMap<>(StationType.class);
        private final List<Ticket> tickets = new ArrayList<>();

        private Builder() {
        }

        public Builder withClock(IClock clock) {
            this.clock = clock;
            return this;
        }

        public Builder withPolicy(IExpoPolicy policy) {
            this.policy = policy;
            return this;
        }

        public Builder withEventBus(IKitchenSubject bus) {
            this.bus = bus;
            return this;
        }

        public Builder addStation(Station station) {
            stations.put(station.type(), station);
            return this;
        }

        public Builder addTickets(List<Ticket> tickets) {
            this.tickets.addAll(tickets);
            return this;
        }

        public Kitchen build() {
            require(clock != null, "a clock");
            require(policy != null, "an expo policy");
            require(bus != null, "an event bus");
            require(!stations.isEmpty(), "at least one station");
            requireStationsForEveryItem();
            return new Kitchen(clock, policy, bus, stations, tickets);
        }

        private void requireStationsForEveryItem() {
            for (Ticket ticket : tickets) {
                for (OrderItem item : ticket.items()) {
                    require(stations.containsKey(item.station()),
                            "a " + item.station() + " station for " + item.name() + " on " + ticket);
                }
            }
        }

        private static void require(boolean present, String missing) {
            if (!present) {
                throw new IllegalStateException("Kitchen needs " + missing);
            }
        }
    }
}
