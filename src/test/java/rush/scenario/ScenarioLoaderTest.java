package rush.scenario;

import org.junit.jupiter.api.Test;
import rush.menu.Menu;
import rush.menu.StationType;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ScenarioLoaderTest {
    @Test
    void readsTheFridayRushMenuAndOrders() throws IOException {
        Scenario scenario = FridayRush.load();
        Menu menu = scenario.toMenu();

        assertEquals(12, scenario.orders().size());
        assertEquals(StationType.GRILL, menu.getItem("Ribeye").station());
        assertEquals(9, menu.getItem("Ribeye").prepTicks());
    }

    @Test
    void firstOrderComesThroughAsWritten() throws IOException {
        Scenario.Order first = FridayRush.load().orders().get(0);

        assertEquals(4, first.table());
        assertEquals(0, first.arrivalTick());
        assertEquals(4, first.items().size());
    }

    @Test
    void scenarioWithoutOrdersIsRejected() {
        ScenarioLoader loader = new ScenarioLoader();

        assertThrows(IllegalArgumentException.class, () -> loader.load(new StringReader("{\"menu\": []}")));
    }

    @Test
    void emptyFileIsRejected() {
        ScenarioLoader loader = new ScenarioLoader();

        assertThrows(IllegalArgumentException.class, () -> loader.load(new StringReader("")));
    }
}
