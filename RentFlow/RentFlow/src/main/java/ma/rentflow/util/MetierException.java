package ma.rentflow.util;

public class MetierException extends Exception {
    private static final long serialVersionUID = 1L;

    public MetierException(String message) {
        super(message);
    }

    public MetierException(String message, Throwable cause) {
        super(message, cause);
    }
}