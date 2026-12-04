package gym3.validator;

import gym3.util.ValidationUtils;

import java.util.Optional;

public record NonEmptyRule(String fieldName) implements ValidationRule<String> {
    @Override
    public Optional<String> validate(String value) {
        return ValidationUtils.isBlank(value)
                ? Optional.of(fieldName + " is required.")
                : Optional.empty();
    }
}
