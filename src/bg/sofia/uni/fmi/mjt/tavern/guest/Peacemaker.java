package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Peacemaker extends Guest {
    private static final int DRUNK_THRESHOLD = 5;

    public Peacemaker(String name) {
        super(name);
    }

    @Override
    protected int getDrunkThreshold() {
        return DRUNK_THRESHOLD;
    }

    @Override
    protected Mood onInsulted() {
        return getMood();
    }

    @Override
    protected Mood onCheated() {
        return getMood();
    }

    @Override
    public void influenceMood(Guest other) {
        other.calmDownMood();
    }
}
