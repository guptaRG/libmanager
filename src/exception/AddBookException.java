package exception;

public class AddBookException extends RuntimeException {

    public AddBookException(String message, Throwable cause) {
        super(message, cause);
    }

}
