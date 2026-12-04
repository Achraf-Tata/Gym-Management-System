package gym3.validator;

import java.util.ArrayList;
import java.util.List;

public final class CompositeValidator<T> {
    private final List<ValidationRule<T>> rules;

    public CompositeValidator(List<ValidationRule<T>> rules) {
        this.rules = List.copyOf(rules);
    }

    public ValidationResult validate(T target) {
        List<String> errors = new ArrayList<>();
        for (ValidationRule<T> rule : rules) {
            rule.validate(target).ifPresent(errors::add);
        }
        return ValidationResult.fromErrors(errors);
    }
}
