package bg.sofia.uni.fmi.mjt.tavern.event;

public record Pay(String guest, int amount) implements Event {
    public Pay {
        if (guest == null || guest.isBlank()) {
            throw new IllegalArgumentException("Guest names must not be null or blank");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be a positive number");
        }
    }
}
