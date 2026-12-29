package bg.sofia.uni.fmi.mjt.tavern.guest;

import java.util.Objects;

public abstract class Guest {
    private final String name;
    private Mood mood;
    private int rakias;
    private int tab;

    public Guest(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Guest names must not be null or blank");
        }
        this.name = name;
        mood = Mood.CALM;
        rakias = 0;
        tab = 0;
    }

    public String getName() {
        return name;
    }

    public Mood getMood() {
        return mood;
    }

    public int getRakias() {
        return rakias;
    }

    public int getTab() {
        return tab;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Guest guest = (Guest) o;
        return Objects.equals(name, guest.name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }

    public void reset() {
        mood = Mood.CALM;
        rakias = 0;
        tab = 0;
    }

    public void order(int rakias, int rakiaPrice) {
        this.rakias += rakias;
        tab += rakias * rakiaPrice;
    }

    public void pay(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount paid must be a positive number");
        }
        if (amount > tab) {
            tab = 0;
        } else {
            tab -= amount;
        }
    }

    protected void escalateMood() {
        mood = mood.escalate();
    }

    protected void calmDownMood() {
        mood = mood.calmDown();
    }

    public void influenceMood(Guest other) {
    }

    protected abstract int getDrunkThreshold();

    public boolean isDrunk() {
        return rakias >= getDrunkThreshold();
    }

    protected abstract Mood onInsulted();

    protected abstract Mood onCheated();

    public void reactOnInsult() {
        changeMood(onInsulted());
    }

    public void reactOnCheating() {
        changeMood(onCheated());
    }

    private void changeMood(Mood reactionMood) {
        Mood newMood = reactionMood;
        boolean moodWorsened = mood.ordinal() < reactionMood.ordinal();
        if (isDrunk() && moodWorsened) {
            newMood = reactionMood.escalate();
        }
        mood = newMood;
    }
}
