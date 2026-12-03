package gym3.validator;

import gym3.util.ValidationUtils;

public class EmailValidator {

    public boolean isValid(String email) {
        return ValidationUtils.isValidEmail(email);
    }
}
