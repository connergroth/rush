package rush.clock;

public class TickingClock implements IClock {
    private int tick = 0;

    @Override
    public int currentTick() {
        return tick;
    }

    @Override
    public void advance() {
        tick++;
    }
}
