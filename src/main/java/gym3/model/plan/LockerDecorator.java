package gym3.model.plan;

public final class LockerDecorator extends MembershipPlanDecorator {
    public LockerDecorator(MembershipPlan plan, double fee) {
        super(plan, fee, "Locker");
    }

    @Override
    protected MembershipPlanDecorator copyWith(MembershipPlan plan, double fee) {
        return new LockerDecorator(plan, fee);
    }
}
