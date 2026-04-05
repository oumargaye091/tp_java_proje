package exception;

public class BibliothequeException extends RuntimeException {
    public BibliothequeException(String message) {
        super(message);
    }

    public BibliothequeException(String message, Throwable cause) {
        super(message, cause);
    }
}
