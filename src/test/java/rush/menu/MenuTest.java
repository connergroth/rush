package rush.menu;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MenuTest {
    private final Menu menu = new Menu(List.of(new MenuItem("Caesar Salad", StationType.COLD, 2)));

    @Test
    void findsItemsIgnoringCaseAndSpaces() {
        assertEquals("Caesar Salad", menu.getItem("  caesar SALAD ").name());
    }

    @Test
    void unknownItemIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> menu.getItem("Lobster"));
    }

    @Test
    void menuItemNeedsANameAStationAndPrepTime() {
        assertThrows(IllegalArgumentException.class, () -> new MenuItem(" ", StationType.COLD, 2));
        assertThrows(IllegalArgumentException.class, () -> new MenuItem("Salad", null, 2));
        assertThrows(IllegalArgumentException.class, () -> new MenuItem("Salad", StationType.COLD, 0));
    }
}
