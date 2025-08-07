package exceptions;

public class ContactNotFoundException extends Exception{

    private static final String MESSAGE = "Contact does not exist.";

    @Override
    public String getMessage() {
        return MESSAGE;
    }
}
