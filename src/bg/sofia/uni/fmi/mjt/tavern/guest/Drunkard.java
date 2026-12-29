package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Drunkard extends Guest {
    private static final int DRUNK_THRESHOLD = 2;

    public Drunkard(String name) {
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
        return getMood();
    }

}
