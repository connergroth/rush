package rush.tickets;

import rush.menu.MenuItem;
import rush.menu.StationType;

public class OrderItem {
    private static final int NOT_DONE = -1;

    private final MenuItem menuItem;
    private final int ticketId;
    private int completedTick = NOT_DONE;

    OrderItem(MenuItem menuItem, int ticketId) {
        this.menuItem = menuItem;
        this.ticketId = ticketId;
    }

    public String name() {
        return menuItem.name();
    }

    public StationType station() {
        return menuItem.station();
    }

    public int prepTicks() {
        return menuItem.prepTicks();
    }

    public boolean isDone() {
        return completedTick != NOT_DONE;
    }

    public int completedTick() {
        return completedTick;
    }

    public void markDone(int tick) {
        completedTick = tick;
    }

    @Override
    public String toString() {
        return name() + " for #" + ticketId;
    }
}
