package gym3.model.plan;

public final class TrainerSessionDecorator extends MembershipPlanDecorator {
    public TrainerSessionDecorator(MembershipPlan plan, double fee) {
        super(plan, fee, "Personal trainer session");
    }

    @Override
    protected MembershipPlanDecorator copyWith(MembershipPlan plan, double fee) {
        return new TrainerSessionDecorator(plan, fee);
    }
}
