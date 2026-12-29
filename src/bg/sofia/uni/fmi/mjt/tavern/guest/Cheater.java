package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Cheater extends Guest {
    private static final int DRUNK_THRESHOLD = 3;

    public Cheater(String name) {
        super(name);
    }

    @Override
    protected int getDrunkThreshold() {
        return DRUNK_THRESHOLD;
    }

    @Override
    protected Mood onInsulted() {
        return getMood().escalate();
    }

    @Override
    protected Mood onCheated() {
        return getMood().calmDown();
    }

}
