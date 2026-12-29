package bg.sofia.uni.fmi.mjt.tavern.exception;

public class BrawlException extends RuntimeException {
    public BrawlException(String message, ProvocationException cause) {
        super(message, cause);
    }
}
