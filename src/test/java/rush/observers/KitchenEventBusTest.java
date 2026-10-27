package rush.observers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class KitchenEventBusTest {
    private KitchenEventBus bus;

    @BeforeEach
    void setUp() {
        bus = new KitchenEventBus();
    }

    @Test
    void observersGetTheEventsTheyAttachedFor() {
        RecordingObserver firedOnly = new RecordingObserver();
        RecordingObserver everything = new RecordingObserver();
        bus.attach(firedOnly, List.of(EventType.TICKET_FIRED));
        bus.attach(everything);

        bus.postEvent(EventType.TICKET_ARRIVED, "[t=0] #1 (table 4)");
        bus.postEvent(EventType.TICKET_FIRED, "[t=0] #1 (table 4)");

        assertEquals(List.of("[t=0] #1 (table 4)"), firedOnly.messages());
        assertEquals(1, firedOnly.count(EventType.TICKET_FIRED));
        assertEquals(2, everything.messages().size());
    }

    @Test
    void observerAttachedTwiceIsNotifiedOnce() {
        RecordingObserver observer = new RecordingObserver();
        bus.attach(observer);
        bus.attach(observer, List.of(EventType.TICKET_FIRED));

        bus.postEvent(EventType.TICKET_FIRED, "[t=3] #2 (table 7)");

        assertEquals(1, observer.count(EventType.TICKET_FIRED));
    }

    @Test
    void postingWithNobodyAttachedDoesNothing() {
        assertDoesNotThrow(() -> bus.postEvent(EventType.TICK_COMPLETED, "[t=0]"));
    }
}
