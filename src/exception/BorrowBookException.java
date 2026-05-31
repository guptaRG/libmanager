package exception;

public class BorrowBookException extends RuntimeException {

    public BorrowBookException(String message, Throwable cause) {
        super(message, cause);
    }
}
