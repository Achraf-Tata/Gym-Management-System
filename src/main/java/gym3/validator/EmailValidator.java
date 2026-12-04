package gym3.validator;

public class EmailValidator {

    private static final EmailFormatRule EMAIL_FORMAT = new EmailFormatRule();

    public boolean isValid(String email) {
        return EMAIL_FORMAT.validate(email).isEmpty();
    }
}
