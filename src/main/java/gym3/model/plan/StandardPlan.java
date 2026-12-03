package gym3.model.plan;

public class StandardPlan extends AbstractMembershipPlan {

    public StandardPlan() {
        super("Standard Monthly", 1500.0, "Standard monthly gym membership access", 30);
    }

    public StandardPlan(String name, double price, String description, int durationDays) {
        super(name, price, description, durationDays);
    }

    public StandardPlan(StandardPlan source) {
        super(source);
    }

    @Override
    public MembershipPlan copy() {
        return new StandardPlan(this);
    }
}
