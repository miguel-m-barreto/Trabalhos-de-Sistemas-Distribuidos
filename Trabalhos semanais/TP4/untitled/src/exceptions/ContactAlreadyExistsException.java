package exceptions;

public class ContactAlreadyExistsException extends Exception {
    private static final String MESSAGE = "Contact already exists.";
    @Override
    public String getMessage() {
        return MESSAGE;
    }
}
