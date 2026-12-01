package rush.observers;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MetricsObserverTest {
    private final MetricsObserver metrics = new MetricsObserver();

    @Test
    void countsEachEventType() {
        metrics.update(EventType.TICKET_ARRIVED, "[t=0] #1 (table 4)");
        metrics.update(EventType.TICKET_ARRIVED, "[t=0] #2 (table 7)");
        metrics.update(EventType.TICKET_FIRED, "[t=0] #1 (table 4)");

        assertEquals(2, metrics.count(EventType.TICKET_ARRIVED));
        assertEquals(1, metrics.count(EventType.TICKET_FIRED));
        assertEquals(0, metrics.count(EventType.TICKET_SERVED));
    }

    @Test
    void reportSummarisesTheCounts() {
        metrics.update(EventType.TICKET_ARRIVED, "[t=0] #1 (table 4)");
        metrics.update(EventType.TICKET_FIRED, "[t=0] #1 (table 4)");
        metrics.update(EventType.ITEM_COMPLETED, "[t=2] Salad for #1 at COLD");
        metrics.update(EventType.TICKET_SERVED, "[t=2] #1 (table 4) in 2 ticks");
        metrics.update(EventType.TICK_COMPLETED, "[t=2]");

        assertEquals("Over 1 ticks the kitchen took 1 tickets, fired 1, cooked 1 items and served 1 tickets.",
                metrics.report());
    }
}
