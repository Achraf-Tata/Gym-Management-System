package gym3.validator;

import gym3.util.ValidationUtils;

import java.util.Optional;

public record PositiveAmountRule(String message) implements ValidationRule<Double> {
    @Override
    public Optional<String> validate(Double amount) {
        return amount != null && ValidationUtils.isPositiveAmount(amount)
                ? Optional.empty()
                : Optional.of(message);
    }
}
