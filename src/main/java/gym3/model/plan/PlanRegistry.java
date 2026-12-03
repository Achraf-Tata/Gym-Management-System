package gym3.model.plan;

import gym3.exception.EntityNotFoundException;
import gym3.exception.ValidationException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class PlanRegistry {

    public static final String STANDARD_PLAN = "STANDARD";
    public static final String ANNUAL_PLAN = "ANNUAL";
    public static final String PROMO_MONTHLY_PLAN = "PROMO_MONTHLY";

    private final Map<String, MembershipPlan> prototypes = new LinkedHashMap<>();

    public PlanRegistry() {
        StandardPlan standard = new StandardPlan();
        registerPlan(STANDARD_PLAN, standard);
        registerPlan(ANNUAL_PLAN, new AnnualPlan());

        MembershipPlan promo = standard.copy();
        promo.setPrice(1200.0);
        promo.setDescription("Promotional monthly gym membership offer");
        registerPlan(PROMO_MONTHLY_PLAN, promo);
    }

    public void registerPlan(String key, MembershipPlan prototype) {
        String normalizedKey = normalizeKey(key);
        if (prototype == null) {
            throw new ValidationException("Membership plan prototype cannot be null");
        }
        prototypes.put(normalizedKey, prototype.copy());
    }

    public MembershipPlan createPlan(String key) {
        String normalizedKey = normalizeKey(key);
        MembershipPlan prototype = prototypes.get(normalizedKey);
        if (prototype == null) {
            throw new EntityNotFoundException("No membership plan template found for key: " + key);
        }
        return prototype.copy();
    }

    public MembershipPlan createPlan(String key, double customPrice) {
        MembershipPlan cloned = createPlan(key);
        cloned.setPrice(customPrice);
        return cloned;
    }

    public MembershipPlan selectPlanForDuration(long days) {
        if (days <= 0) {
            throw new ValidationException("Membership duration must be positive");
        }
        return days >= 365 ? createPlan(ANNUAL_PLAN) : createPlan(STANDARD_PLAN);
    }

    public Set<String> getAvailablePlanKeys() {
        return Collections.unmodifiableSet(prototypes.keySet());
    }

    private String normalizeKey(String key) {
        if (key == null || key.isBlank()) {
            throw new ValidationException("Plan key cannot be null or blank");
        }
        return key.trim().toUpperCase(Locale.ROOT);
    }
}
