package rush.clock;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TickingClockTest {
    @Test
    void startsAtZeroAndCountsUpOneTickAtATime() {
        TickingClock clock = new TickingClock();
        assertEquals(0, clock.currentTick());

        clock.advance();
        clock.advance();

        assertEquals(2, clock.currentTick());
    }
}
