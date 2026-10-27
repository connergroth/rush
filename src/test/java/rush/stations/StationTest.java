package rush.stations;

import org.junit.jupiter.api.Test;
import rush.menu.MenuItem;
import rush.menu.StationType;
import rush.observers.EventType;
import rush.observers.KitchenEventBus;
import rush.observers.RecordingObserver;
import rush.tickets.OrderItem;
import rush.tickets.Ticket;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class StationTest {
    private final KitchenEventBus bus = new KitchenEventBus();

    private static List<OrderItem> itemsOf(MenuItem menuItem, int count) {
        return new Ticket(1, 1, 0, Collections.nCopies(count, menuItem)).items();
    }

    private static void enqueueAll(Station station, List<OrderItem> items) {
        for (OrderItem item : items) {
            station.enqueue(item);
        }
    }

    @Test
    void grillNeverRunsMoreThanFourItems() {
        GrillStation grill = new GrillStation(bus);
        List<OrderItem> burgers = itemsOf(new MenuItem("Burger", StationType.GRILL, 3), 6);
        enqueueAll(grill, burgers);

        for (int tick = 0; tick < 10; tick++) {
            grill.tick(tick);
            assertTrue(grill.activeCount() <= 4, "grill had " + grill.activeCount() + " items at t=" + tick);
        }
        assertTrue(burgers.get(5).isDone());
    }

    @Test
    void threeTickItemCompletesThreeTicksAfterItStarts() {
        RecordingObserver observer = new RecordingObserver();
        bus.attach(observer, List.of(EventType.ITEM_COMPLETED));
        GrillStation grill = new GrillStation(bus);
        OrderItem burger = itemsOf(new MenuItem("Burger", StationType.GRILL, 3), 1).get(0);
        grill.enqueue(burger);

        grill.tick(0);
        grill.tick(1);
        grill.tick(2);
        assertFalse(burger.isDone());

        grill.tick(3);
        assertEquals(3, burger.completedTick());
        assertEquals(List.of("[t=3] Burger for #1 at GRILL"), observer.messages());
    }

    @Test
    void crowdedSautePanTakesATickLonger() {
        SauteStation saute = new SauteStation(bus);
        List<OrderItem> scampi = itemsOf(new MenuItem("Scampi", StationType.SAUTE, 2), 3);
        enqueueAll(saute, scampi);

        saute.tick(0);
        saute.tick(1);
        saute.tick(2);

        // the first two started on a quiet stove, the third went in next to two pans
        assertEquals(2, scampi.get(0).completedTick());
        assertEquals(2, scampi.get(1).completedTick());
        assertFalse(scampi.get(2).isDone());
        saute.tick(3);
        assertEquals(3, scampi.get(2).completedTick());
    }

    @Test
    void fryerOnlyHoldsTwoBaskets() {
        FryStation fryer = new FryStation(bus);
        List<OrderItem> fries = itemsOf(new MenuItem("Fries", StationType.FRY, 1), 3);
        enqueueAll(fryer, fries);

        fryer.tick(0);
        assertEquals(2, fryer.activeCount());
        fryer.tick(1);
        fryer.tick(2);

        assertEquals(1, fries.get(1).completedTick());
        assertEquals(2, fries.get(2).completedTick());
    }

    @Test
    void coldStationOnlyPlatesTwoAtATime() {
        ColdStation cold = new ColdStation(bus);
        enqueueAll(cold, itemsOf(new MenuItem("Salad", StationType.COLD, 2), 3));

        cold.tick(0);

        assertEquals(2, cold.activeCount());
        assertEquals(StationType.COLD, cold.type());
    }
}
