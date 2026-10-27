package rush.scenario;

import rush.menu.Menu;
import rush.menu.MenuItem;
import rush.menu.StationType;

import java.util.ArrayList;
import java.util.List;

// Matches the layout of the scenario JSON file. Gson fills in these fields when it reads the file.
public class Scenario {
    private List<MenuLine> menu;
    private List<Order> orders;

    private static class MenuLine {
        private String name;
        private StationType station;
        private int prepTicks;

        MenuItem toMenuItem() {
            return new MenuItem(name, station, prepTicks);
        }
    }

    public static class Order {
        private int table;
        private int arrivalTick;
        private List<String> items;

        public int table() {
            return table;
        }

        public int arrivalTick() {
            return arrivalTick;
        }

        public List<String> items() {
            return items;
        }
    }

    public boolean isComplete() {
        return menu != null && orders != null;
    }

    public List<Order> orders() {
        return orders;
    }

    public Menu toMenu() {
        List<MenuItem> items = new ArrayList<>();
        for (MenuLine line : menu) {
            items.add(line.toMenuItem());
        }
        return new Menu(items);
    }
}
