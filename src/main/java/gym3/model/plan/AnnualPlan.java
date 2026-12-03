package gym3.model.plan;

public class AnnualPlan extends AbstractMembershipPlan {

    private boolean includesPersonalTrainer;

    public AnnualPlan() {
        super("Annual Membership", 15000.0, "Full-year gym access with annual savings", 365);
        this.includesPersonalTrainer = true;
    }

    public AnnualPlan(String name, double price, String description, int durationDays, boolean includesPersonalTrainer) {
        super(name, price, description, durationDays);
        this.includesPersonalTrainer = includesPersonalTrainer;
    }

    public AnnualPlan(AnnualPlan source) {
        super(source);
        this.includesPersonalTrainer = source.includesPersonalTrainer;
    }

    public boolean isIncludesPersonalTrainer() {
        return includesPersonalTrainer;
    }

    public void setIncludesPersonalTrainer(boolean includesPersonalTrainer) {
        this.includesPersonalTrainer = includesPersonalTrainer;
    }

    @Override
    public MembershipPlan copy() {
        return new AnnualPlan(this);
    }
}
