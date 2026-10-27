package rush.observers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class KitchenEventBus implements IKitchenSubject {
    private final Map<EventType, List<IKitchenObserver>> observers = new HashMap<>();

    @Override
    public void attach(IKitchenObserver observer) {
        attach(observer, List.of(EventType.ALL));
    }

    @Override
    public void attach(IKitchenObserver observer, List<EventType> events) {
        for (EventType event : events) {
            observers.putIfAbsent(event, new ArrayList<>());
            observers.get(event).add(observer);
        }
    }

    @Override
    public void postEvent(EventType type, String message) {
        // A set, so an observer that signed up for ALL and for this event only hears it once.
        Set<IKitchenObserver> observersToNotify = new LinkedHashSet<>();
        observersToNotify.addAll(observers.getOrDefault(type, List.of()));
        observersToNotify.addAll(observers.getOrDefault(EventType.ALL, List.of()));

        for (IKitchenObserver observer : observersToNotify) {
            observer.update(type, message);
        }
    }
}
