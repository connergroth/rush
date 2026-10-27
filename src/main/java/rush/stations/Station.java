package rush.stations;

import rush.clock.TickLabel;
import rush.menu.StationType;
import rush.observers.EventType;
import rush.observers.IKitchenSubject;
import rush.tickets.OrderItem;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;

public abstract class Station {
    private final StationType type;
    private final IKitchenSubject bus;
    private final Queue<OrderItem> queue = new ArrayDeque<>();
    private final List<InProgress> active = new ArrayList<>();

    protected Station(StationType type, IKitchenSubject bus) {
        this.type = type;
        this.bus = bus;
    }

    // Every station does these steps in this order. Subclasses only change capacity and cook time.
    public final void tick(int now) {
        cookActiveItems();
        finishCookedItems(now);
        startQueuedItems();
    }

    public void enqueue(OrderItem item) {
        queue.add(item);
    }

    public StationType type() {
        return type;
    }

    protected int activeCount() {
        return active.size();
    }

    protected abstract int capacity();

    protected int cookTime(OrderItem item) {
        return item.prepTicks();
    }

    private void cookActiveItems() {
        for (InProgress inProgress : active) {
            inProgress.cookOneTick();
        }
    }

    private void finishCookedItems(int now) {
        Iterator<InProgress> cooking = active.iterator();
        while (cooking.hasNext()) {
            InProgress inProgress = cooking.next();
            if (inProgress.isDone()) {
                cooking.remove();
                OrderItem item = inProgress.item();
                item.markDone(now);
                bus.postEvent(EventType.ITEM_COMPLETED, TickLabel.of(now, item + " at " + type));
            }
        }
    }

    private void startQueuedItems() {
        while (active.size() < capacity() && !queue.isEmpty()) {
            OrderItem next = queue.poll();
            active.add(new InProgress(next, cookTime(next)));
        }
    }

    private static class InProgress {
        private final OrderItem item;
        private int remaining;

        InProgress(OrderItem item, int remaining) {
            this.item = item;
            this.remaining = remaining;
        }

        OrderItem item() {
            return item;
        }

        void cookOneTick() {
            remaining--;
        }

        boolean isDone() {
            return remaining <= 0;
        }
    }
}
