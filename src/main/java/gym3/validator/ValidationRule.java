package gym3.validator;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@FunctionalInterface
public interface ValidationRule<T> extends ValidationComponent<T> {
    Optional<String> validate(T target);

    @Override
    default List<String> errors(T target) {
        return validate(target).stream().toList();
    }

    default <S> ValidationRule<S> forField(Function<S, T> field) {
        return target -> validate(field.apply(target));
    }
}
