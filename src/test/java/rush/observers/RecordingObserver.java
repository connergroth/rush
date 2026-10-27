package rush.observers;

import java.util.ArrayList;
import java.util.List;

public class RecordingObserver implements IKitchenObserver {
    private final List<EventType> types = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();

    @Override
    public void update(EventType type, String message) {
        types.add(type);
        messages.add(message);
    }

    public List<String> messages() {
        return messages;
    }

    public List<String> messagesOf(EventType type) {
        List<String> matching = new ArrayList<>();
        for (int i = 0; i < types.size(); i++) {
            if (types.get(i) == type) {
                matching.add(messages.get(i));
            }
        }
        return matching;
    }

    public int count(EventType type) {
        int count = 0;
        for (EventType seen : types) {
            if (seen == type) {
                count++;
            }
        }
        return count;
    }
}
