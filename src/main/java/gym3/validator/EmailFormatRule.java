package gym3.validator;

import gym3.util.ValidationUtils;

import java.util.Optional;

public final class EmailFormatRule implements ValidationRule<String> {
    @Override
    public Optional<String> validate(String email) {
        return ValidationUtils.isValidEmail(email)
                ? Optional.empty()
                : Optional.of("A valid email address is required.");
    }
}
