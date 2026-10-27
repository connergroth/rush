package rush.tickets;

import rush.menu.MenuItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Ticket {
    private static final int NOT_YET = -1;

    private final int id;
    private final int table;
    private final int arrivalTick;
    private final List<OrderItem> items = new ArrayList<>();
    private int servedTick = NOT_YET;

    public Ticket(int id, int table, int arrivalTick, List<MenuItem> menuItems) {
        if (menuItems.isEmpty()) {
            throw new IllegalArgumentException("Ticket #" + id + " has no items");
        }
        this.id = id;
        this.table = table;
        this.arrivalTick = arrivalTick;
        for (MenuItem menuItem : menuItems) {
            items.add(new OrderItem(menuItem, id));
        }
    }

    public int table() {
        return table;
    }

    public int arrivalTick() {
        return arrivalTick;
    }

    public List<OrderItem> items() {
        return Collections.unmodifiableList(items);
    }

    public boolean hasArrivedBy(int tick) {
        return arrivalTick <= tick;
    }

    public boolean isComplete() {
        for (OrderItem item : items) {
            if (!item.isDone()) {
                return false;
            }
        }
        return true;
    }

    public void markServed(int tick) {
        if (!isComplete()) {
            throw new IllegalStateException("Ticket #" + id + " can't be served before every item is done");
        }
        servedTick = tick;
    }

    public boolean isServed() {
        return servedTick != NOT_YET;
    }

    public boolean arrivedBefore(Ticket other) {
        if (arrivalTick != other.arrivalTick) {
            return arrivalTick < other.arrivalTick;
        }
        return id < other.id;
    }

    public int longestPrep() {
        int longest = 0;
        for (OrderItem item : items) {
            longest = Math.max(longest, item.prepTicks());
        }
        return longest;
    }

    public int shortestPrep() {
        int shortest = Integer.MAX_VALUE;
        for (OrderItem item : items) {
            shortest = Math.min(shortest, item.prepTicks());
        }
        return shortest;
    }

    public int prepSpread() {
        return longestPrep() - shortestPrep();
    }

    public int ticketTime() {
        return servedTick - arrivalTick;
    }

    // How long the first finished plate sat at the pass waiting for the rest of the table.
    public int waitAtPass() {
        int firstDone = servedTick;
        for (OrderItem item : items) {
            firstDone = Math.min(firstDone, item.completedTick());
        }
        return servedTick - firstDone;
    }

    @Override
    public String toString() {
        return "#" + id + " (table " + table + ")";
    }
}
