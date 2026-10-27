package rush.stations;

import rush.menu.StationType;
import rush.observers.IKitchenSubject;

public class ColdStation extends Station {
    private static final int CAPACITY = 2;

    public ColdStation(IKitchenSubject bus) {
        super(StationType.COLD, bus);
    }

    @Override
    protected int capacity() {
        return CAPACITY;
    }
}
