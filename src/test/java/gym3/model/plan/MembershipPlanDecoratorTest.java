package gym3.model.plan;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MembershipPlanDecoratorTest {
    @Test
    void stacksFeesAndDescriptionsInOrder() {
        MembershipPlan base = new StandardPlan("Monthly", 100, "Gym access", 30);
        MembershipPlan plan = new NutritionPlanDecorator(
                new TrainerSessionDecorator(new LockerDecorator(base, 5), 20), 10);

        assertThat(plan.getName()).isEqualTo("Monthly");
        assertThat(plan.getPrice()).isEqualTo(135);
        assertThat(plan.getDescription()).isEqualTo("Gym access + Locker + Personal trainer session + Nutrition plan");
        assertThat(plan.getDurationDays()).isEqualTo(30);
        assertThat(base.getPrice()).isEqualTo(100);
    }

    @Test
    void registryCopiesDecoratorsAndAllowsAWholePackagePrice() {
        MembershipPlan plan = new TrainerSessionDecorator(new LockerDecorator(new StandardPlan(), 5), 20);
        plan.setDescription("Monthly package");
        PlanRegistry registry = new PlanRegistry();
        registry.registerPlan("PACKAGE", plan);

        MembershipPlan customized = registry.createPlan("PACKAGE", 100);
        customized.setDurationDays(45);

        assertThat(customized.getPrice()).isEqualTo(100);
        assertThat(customized.getDurationDays()).isEqualTo(45);
        assertThat(customized.getDescription()).isEqualTo("Monthly package");
        assertThat(registry.createPlan("PACKAGE").getPrice()).isEqualTo(1525);
        assertThat(registry.createPlan("PACKAGE").getDurationDays()).isEqualTo(30);
    }
}
