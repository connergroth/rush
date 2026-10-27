package rush.menu;

public class MenuItem {
    private final String name;
    private final StationType station;
    private final int prepTicks;

    public MenuItem(String name, StationType station, int prepTicks) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Menu item needs a name");
        }
        if (station == null) {
            throw new IllegalArgumentException("Menu item " + name + " needs a station");
        }
        if (prepTicks <= 0) {
            throw new IllegalArgumentException("Menu item " + name + " needs prepTicks > 0, got " + prepTicks);
        }
        this.name = name;
        this.station = station;
        this.prepTicks = prepTicks;
    }

    public String name() {
        return name;
    }

    public StationType station() {
        return station;
    }

    public int prepTicks() {
        return prepTicks;
    }
}
