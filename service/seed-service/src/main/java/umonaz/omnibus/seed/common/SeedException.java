package umonaz.omnibus.seed.common;

public class SeedException extends RuntimeException {

    public SeedException(final String message) {
        super(message);
    }

    public SeedException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
