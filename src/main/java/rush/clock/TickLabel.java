package rush.clock;

public class TickLabel {
    private static final String START = "[t=";
    private static final String END = "]";
    private static final String SPACE = " ";

    private TickLabel() {
    }

    public static String of(int tick) {
        return START + tick + END;
    }

    public static String of(int tick, String text) {
        return of(tick) + SPACE + text;
    }
}
