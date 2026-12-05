package gym3.model.plan;

public final class NutritionPlanDecorator extends MembershipPlanDecorator {
    public NutritionPlanDecorator(MembershipPlan plan, double fee) {
        super(plan, fee, "Nutrition plan");
    }

    @Override
    protected MembershipPlanDecorator copyWith(MembershipPlan plan, double fee) {
        return new NutritionPlanDecorator(plan, fee);
    }
}
