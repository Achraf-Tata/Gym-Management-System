package gym3.model.plan;

import gym3.exception.ValidationException;

public abstract class AbstractMembershipPlan implements MembershipPlan {

    private final String name;
    private double price;
    private String description;
    private int durationDays;

    protected AbstractMembershipPlan(String name, double price, String description, int durationDays) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Plan name cannot be null or blank");
        }
        this.name = name;
        setPrice(price);
        setDescription(description);
        setDurationDays(durationDays);
    }

    protected AbstractMembershipPlan(AbstractMembershipPlan source) {
        if (source == null) {
            throw new ValidationException("Source plan cannot be null");
        }
        this.name = source.name;
        this.price = source.price;
        this.description = source.description;
        this.durationDays = source.durationDays;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public double getPrice() {
        return price;
    }

    @Override
    public void setPrice(double price) {
        if (price < 0) {
            throw new ValidationException("Plan price cannot be negative");
        }
        this.price = price;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new ValidationException("Plan description cannot be null or blank");
        }
        this.description = description;
    }

    @Override
    public int getDurationDays() {
        return durationDays;
    }

    @Override
    public void setDurationDays(int durationDays) {
        if (durationDays <= 0) {
            throw new ValidationException("Plan duration must be positive");
        }
        this.durationDays = durationDays;
    }
}
