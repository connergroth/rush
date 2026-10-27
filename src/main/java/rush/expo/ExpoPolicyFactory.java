package rush.expo;

public class ExpoPolicyFactory {
    public static final String FIFO = "fifo";
    private static final String SHORTEST = "shortest";
    private static final String COURSE_SYNC = "coursesync";

    public IExpoPolicy createPolicy(String name) {
        switch (name) {
            case FIFO:
                return new FifoPolicy();
            case SHORTEST:
                return new ShortestPrepPolicy();
            case COURSE_SYNC:
                return new CourseSyncPolicy();
            default:
                throw new IllegalArgumentException("Unknown policy " + name
                        + ", pick one of " + FIFO + ", " + SHORTEST + ", " + COURSE_SYNC);
        }
    }
}
