package rush.observers;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TextViewObserverTest {
    @Test
    void printsTheEventTypeAndMessage() {
        ByteArrayOutputStream screen = new ByteArrayOutputStream();
        TextViewObserver view = new TextViewObserver(new PrintStream(screen));

        view.update(EventType.TICKET_FIRED, "[t=1] #2 (table 7)");

        assertEquals("TICKET_FIRED [t=1] #2 (table 7)" + System.lineSeparator(), screen.toString());
    }
}
