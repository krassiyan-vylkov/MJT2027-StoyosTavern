package bg.sofia.uni.fmi.mjt.tavern.event;

public record Drink(String guest, int rakias) implements Event {
    public Drink {
        if (guest == null || guest.isBlank()) {
            throw new IllegalArgumentException("Guest names must not be null or blank");
        }
        if (rakias <= 0) {
            throw new IllegalArgumentException("Rakias must be a positive number");
        }
    }
}
