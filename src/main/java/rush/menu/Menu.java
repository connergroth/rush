package rush.menu;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Menu {
    private final Map<String, MenuItem> items = new HashMap<>();

    public Menu(List<MenuItem> menuItems) {
        for (MenuItem item : menuItems) {
            items.put(key(item.name()), item);
        }
    }

    public MenuItem getItem(String name) {
        MenuItem item = items.get(key(name));
        if (item == null) {
            throw new IllegalArgumentException("No menu item named " + name);
        }
        return item;
    }

    private static String key(String name) {
        return name.trim().toLowerCase();
    }
}
