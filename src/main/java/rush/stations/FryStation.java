package rush.stations;

import rush.menu.StationType;
import rush.observers.IKitchenSubject;

public class FryStation extends Station {
    private static final int CAPACITY = 2;

    public FryStation(IKitchenSubject bus) {
        super(StationType.FRY, bus);
    }

    @Override
    protected int capacity() {
        return CAPACITY;
    }
}
