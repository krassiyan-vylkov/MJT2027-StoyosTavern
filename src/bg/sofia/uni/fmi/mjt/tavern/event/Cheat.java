package bg.sofia.uni.fmi.mjt.tavern.event;

public record Cheat(String cheater, String victim) implements Event {
    public Cheat {
        if (cheater == null || victim == null || cheater.isBlank() || victim.isBlank()) {
            throw new IllegalArgumentException("Guest names must not be null or blank");
        }
        if (cheater.equals(victim)) {
            throw new IllegalArgumentException("Cheater and victim must not be the same person");
        }
    }
}
