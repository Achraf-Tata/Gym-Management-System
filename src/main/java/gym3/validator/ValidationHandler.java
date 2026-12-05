package gym3.validator;

import gym3.exception.ValidationException;

import java.util.function.ToDoubleFunction;

final class ValidationHandler<T> implements ToDoubleFunction<T> {
    private final ValidationComponent<T> check;
    private final ToDoubleFunction<T> next;

    ValidationHandler(ValidationComponent<T> check, ToDoubleFunction<T> next) {
        this.check = check;
        this.next = next;
    }

    @Override
    public double applyAsDouble(T input) {
        var errors = check.errors(input);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors.get(0));
        }
        return next.applyAsDouble(input);
    }
}
