package gym3.model.plan;

import gym3.exception.ValidationException;

import java.util.Objects;

public abstract class MembershipPlanDecorator implements MembershipPlan {
    private final MembershipPlan plan;
    private final double fee;
    private final String label;
    private Double customPrice;
    private String customDescription;

    protected MembershipPlanDecorator(MembershipPlan plan, double fee, String label) {
        this.plan = Objects.requireNonNull(plan, "plan");
        if (!Double.isFinite(fee) || fee < 0) {
            throw new ValidationException("Add-on fee must be finite and non-negative");
        }
        this.fee = fee;
        this.label = label;
    }

    @Override
    public final MembershipPlan copy() {
        MembershipPlanDecorator copy = copyWith(plan.copy(), fee);
        copy.customPrice = customPrice;
        copy.customDescription = customDescription;
        return copy;
    }

    protected abstract MembershipPlanDecorator copyWith(MembershipPlan plan, double fee);

    @Override
    public final String getName() {
        return plan.getName();
    }

    @Override
    public final double getPrice() {
        return customPrice == null ? plan.getPrice() + fee : customPrice;
    }

    @Override
    public final void setPrice(double price) {
        if (price < 0) {
            throw new ValidationException("Plan price cannot be negative");
        }
        customPrice = price;
    }

    @Override
    public final String getDescription() {
        return customDescription == null ? plan.getDescription() + " + " + label : customDescription;
    }

    @Override
    public final void setDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new ValidationException("Plan description cannot be null or blank");
        }
        customDescription = description;
    }

    @Override
    public final int getDurationDays() {
        return plan.getDurationDays();
    }

    @Override
    public final void setDurationDays(int durationDays) {
        plan.setDurationDays(durationDays);
    }
}
