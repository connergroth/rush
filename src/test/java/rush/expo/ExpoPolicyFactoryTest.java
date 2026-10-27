package rush.expo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ExpoPolicyFactoryTest {
    private final ExpoPolicyFactory factory = new ExpoPolicyFactory();

    @Test
    void createsEachPolicyByName() {
        assertInstanceOf(FifoPolicy.class, factory.createPolicy("fifo"));
        assertInstanceOf(ShortestPrepPolicy.class, factory.createPolicy("shortest"));
        assertInstanceOf(CourseSyncPolicy.class, factory.createPolicy("coursesync"));
    }

    @Test
    void unknownNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> factory.createPolicy("random"));
    }
}
