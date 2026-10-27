package rush.clock;

public class FixedClock implements IClock {
    private int tick;

    public FixedClock(int startTick) {
        this.tick = startTick;
    }

    @Override
    public int currentTick() {
        return tick;
    }

    @Override
    public void advance() {
        tick++;
    }
}
