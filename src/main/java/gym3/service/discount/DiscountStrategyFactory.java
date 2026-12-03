package gym3.service.discount;

import gym3.exception.ValidationException;
import gym3.model.payment.DiscountType;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public class DiscountStrategyFactory {

    private final Map<DiscountType, DiscountStrategy> strategies = new EnumMap<>(DiscountType.class);

    public DiscountStrategyFactory() {
        registerStrategy(DiscountType.NONE, new NoDiscount());
        registerStrategy(DiscountType.STUDENT, new StudentDiscount());
        registerStrategy(DiscountType.ANNUAL_PREPAY, new AnnualPrepayDiscount());
        registerStrategy(DiscountType.VIP, new VIPDiscount());
    }

    public void registerStrategy(DiscountType type, DiscountStrategy strategy) {
        if (type == null || strategy == null) {
            throw new ValidationException("Discount type and strategy cannot be null");
        }
        strategies.put(type, strategy);
    }

    public DiscountStrategy getStrategy(DiscountType type) {
        if (type == null) {
            return strategies.get(DiscountType.NONE);
        }
        DiscountStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new ValidationException("No discount strategy registered for type: " + type);
        }
        return strategy;
    }

    public Set<DiscountType> getSupportedTypes() {
        return Collections.unmodifiableSet(strategies.keySet());
    }

    public Collection<DiscountStrategy> getAvailableStrategies() {
        return Collections.unmodifiableCollection(strategies.values());
    }
}
