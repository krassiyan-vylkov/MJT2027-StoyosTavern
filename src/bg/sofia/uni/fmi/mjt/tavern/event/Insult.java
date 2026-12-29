package bg.sofia.uni.fmi.mjt.tavern.event;

public record Insult(String from, String to) implements Event {
    public Insult {
        if (from == null || to == null || from.isBlank() || to.isBlank()) {
            throw new IllegalArgumentException("Guest names must not be null or blank");
        }
        if (from.equals(to)) {
            throw new IllegalArgumentException("To and from must not be the same person");
        }
    }
}
