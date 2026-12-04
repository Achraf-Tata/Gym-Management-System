package gym3.validator;

import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Function;

public record DateOrderRule<T>(
        Function<T, LocalDate> startDate,
        Function<T, LocalDate> endDate
) implements ValidationRule<T> {
    @Override
    public Optional<String> validate(T target) {
        LocalDate start = startDate.apply(target);
        LocalDate end = endDate.apply(target);
        if (start == null || end == null || end.isAfter(start)) {
            return Optional.empty();
        }
        return Optional.of("End date must be after start date.");
    }
}
