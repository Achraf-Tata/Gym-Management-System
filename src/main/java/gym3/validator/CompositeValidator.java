package gym3.validator;

import java.util.ArrayList;
import java.util.List;

public final class CompositeValidator<T> implements ValidationComponent<T> {
    private final List<ValidationComponent<T>> components;

    public CompositeValidator(List<? extends ValidationComponent<T>> components) {
        this.components = List.copyOf(components);
    }

    public ValidationResult validate(T target) {
        return ValidationResult.fromErrors(errors(target));
    }

    @Override
    public List<String> errors(T target) {
        List<String> errors = new ArrayList<>();
        for (ValidationComponent<T> component : components) {
            errors.addAll(component.errors(target));
        }
        return List.copyOf(errors);
    }
}
