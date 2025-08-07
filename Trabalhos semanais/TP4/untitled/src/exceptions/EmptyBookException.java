package exceptions;

public class EmptyBookException extends Exception {
    private static final String MESSAGE = "Contact book empty.";
    @Override
    public String getMessage() {
        return MESSAGE;
    }
}
