package rush.clock;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TickLabelTest {
    @Test
    void labelsTheTickOnItsOwn() {
        assertEquals("[t=12]", TickLabel.of(12));
    }

    @Test
    void putsTheTickInFrontOfTheMessage() {
        assertEquals("[t=3] #1 (table 4)", TickLabel.of(3, "#1 (table 4)"));
    }
}
