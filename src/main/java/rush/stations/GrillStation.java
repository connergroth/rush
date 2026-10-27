package rush.stations;

import rush.menu.StationType;
import rush.observers.IKitchenSubject;

public class GrillStation extends Station {
    private static final int CAPACITY = 4;

    public GrillStation(IKitchenSubject bus) {
        super(StationType.GRILL, bus);
    }

    @Override
    protected int capacity() {
        return CAPACITY;
    }
}
