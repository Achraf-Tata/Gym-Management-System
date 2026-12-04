package gym3.validator;

import java.util.Optional;
import java.util.function.Function;

@FunctionalInterface
public interface ValidationRule<T> {
    Optional<String> validate(T target);

    default <S> ValidationRule<S> forField(Function<S, T> field) {
        return target -> validate(field.apply(target));
    }
}
