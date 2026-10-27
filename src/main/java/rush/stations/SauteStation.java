package rush.stations;

import rush.menu.StationType;
import rush.observers.IKitchenSubject;
import rush.tickets.OrderItem;

public class SauteStation extends Station {
    private static final int CAPACITY = 3;
    private static final int CROWDED_AT = 2;
    private static final int CROWDED_PENALTY = 1;

    public SauteStation(IKitchenSubject bus) {
        super(StationType.SAUTE, bus);
    }

    @Override
    protected int capacity() {
        return CAPACITY;
    }

    // Crowded pans lose heat, so an item started next to 2+ others takes a tick longer.
    @Override
    protected int cookTime(OrderItem item) {
        if (activeCount() >= CROWDED_AT) {
            return item.prepTicks() + CROWDED_PENALTY;
        }
        return item.prepTicks();
    }
}
