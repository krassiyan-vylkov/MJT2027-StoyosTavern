package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Hothead extends Guest {
    private static final int DRUNK_THRESHOLD = 4;

    public Hothead(String name) {
        super(name);
    }

    @Override
    protected int getDrunkThreshold() {
        return DRUNK_THRESHOLD;
    }

    @Override
    protected Mood onInsulted() {
        return Mood.BRAWLING;
    }

    @Override
    protected Mood onCheated() {
        return getMood().escalate().escalate();
    }

    @Override
    public void influenceMood(Guest other) {
        other.escalateMood();
    }

}
