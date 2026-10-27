package rush.kitchen;

public class RunMetrics {
    private final int tablesServed;
    private final double averageTicketTime;
    private final double averageWaitAtPass;
    private final int maxWaitAtPass;

    public RunMetrics(int tablesServed, double averageTicketTime, double averageWaitAtPass, int maxWaitAtPass) {
        this.tablesServed = tablesServed;
        this.averageTicketTime = averageTicketTime;
        this.averageWaitAtPass = averageWaitAtPass;
        this.maxWaitAtPass = maxWaitAtPass;
    }

    @Override
    public String toString() {
        return String.format("Tables served: %d, average ticket time: %.2f ticks, "
                        + "average wait at the pass: %.2f ticks, max wait at the pass: %d ticks",
                tablesServed, averageTicketTime, averageWaitAtPass, maxWaitAtPass);
    }
}
