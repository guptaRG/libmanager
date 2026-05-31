package exception;

public class InvalidAllocationException extends RuntimeException {

    public InvalidAllocationException(String message, Throwable cause) {
        super(message, cause);
    }
}
