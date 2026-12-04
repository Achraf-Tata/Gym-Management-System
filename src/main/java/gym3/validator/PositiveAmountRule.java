package gym3.validator;

import java.util.Optional;

public record PositiveAmountRule(String message) implements ValidationRule<Double> {
    @Override
    public Optional<String> validate(Double amount) {
        return amount != null && Double.isFinite(amount) && amount > 0
                ? Optional.empty()
                : Optional.of(message);
    }
}
