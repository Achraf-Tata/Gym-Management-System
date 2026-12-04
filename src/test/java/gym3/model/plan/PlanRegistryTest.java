package gym3.model.plan;

import gym3.exception.EntityNotFoundException;
import gym3.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlanRegistryTest {

    private final PlanRegistry registry = new PlanRegistry();

    @Test
    void loadsCanonicalDefaultPlans() {
        assertThat(registry.getAvailablePlanKeys())
                .containsExactlyInAnyOrder(
                        PlanRegistry.STANDARD_PLAN,
                        PlanRegistry.ANNUAL_PLAN,
                        PlanRegistry.PROMO_MONTHLY_PLAN
                );

        MembershipPlan standard = registry.createPlan("standard");
        assertThat(standard).isInstanceOf(StandardPlan.class);
        assertThat(standard.getPrice()).isEqualTo(1500.0);
        assertThat(standard.getDurationDays()).isEqualTo(30);

        MembershipPlan annual = registry.createPlan("  annual  ");
        assertThat(annual).isInstanceOf(AnnualPlan.class);
        assertThat(annual.getPrice()).isEqualTo(15000.0);
        assertThat(annual.getDurationDays()).isEqualTo(365);
        assertThat(((AnnualPlan) annual).isIncludesPersonalTrainer()).isTrue();
    }

    @Test
    void returnsIndependentClonesSoMutationsDoNotLeakToRegistry() {
        AnnualPlan firstClone = (AnnualPlan) registry.createPlan(PlanRegistry.ANNUAL_PLAN);
        firstClone.setPrice(9999.0);
        firstClone.setDescription("Summer campaign");
        firstClone.setDurationDays(400);
        firstClone.setIncludesPersonalTrainer(false);

        AnnualPlan secondClone = (AnnualPlan) registry.createPlan(PlanRegistry.ANNUAL_PLAN);
        assertThat(secondClone).isNotSameAs(firstClone);
        assertThat(secondClone.getPrice()).isEqualTo(15000.0);
        assertThat(secondClone.getDescription()).isEqualTo("Full-year gym access with annual savings");
        assertThat(secondClone.getDurationDays()).isEqualTo(365);
        assertThat(secondClone.isIncludesPersonalTrainer()).isTrue();
    }

    @Test
    void customPriceAndCustomRegisteredTemplatesWorkWithoutMutatingOriginals() {
        MembershipPlan discounted = registry.createPlan(PlanRegistry.STANDARD_PLAN, 1100.0);
        assertThat(discounted.getPrice()).isEqualTo(1100.0);
        assertThat(registry.createPlan(PlanRegistry.STANDARD_PLAN).getPrice()).isEqualTo(1500.0);

        StandardPlan source = new StandardPlan("Student Monthly", 950.0, "Discounted student plan", 30);
        registry.registerPlan("student", source);
        source.setPrice(500.0);

        MembershipPlan clonedStudent = registry.createPlan("STUDENT");
        assertThat(clonedStudent.getName()).isEqualTo("Student Monthly");
        assertThat(clonedStudent.getPrice()).isEqualTo(950.0);
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 30, 364})
    void selectsStandardPlanUnderOneYearBoundary(long days) {
        assertThat(registry.selectPlanForDuration(days)).isInstanceOf(StandardPlan.class);
    }

    @ParameterizedTest
    @ValueSource(longs = {365, 730})
    void selectsAnnualPlanAtOrAbove365Days(long days) {
        assertThat(registry.selectPlanForDuration(days)).isInstanceOf(AnnualPlan.class);
    }

    @Test
    void rejectsInvalidKeysDurationsAndPlanValues() {
        assertThatThrownBy(() -> registry.createPlan("UNKNOWN"))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> registry.registerPlan(" ", new StandardPlan()))
                .isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> registry.registerPlan("VIP", null))
                .isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> registry.selectPlanForDuration(0))
                .isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> registry.selectPlanForDuration(-5))
                .isInstanceOf(ValidationException.class);

        MembershipPlan plan = registry.createPlan(PlanRegistry.STANDARD_PLAN);
        assertThatThrownBy(() -> plan.setPrice(-1.0)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> plan.setDescription(" ")).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> plan.setDurationDays(0)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> new StandardPlan(" ", 100.0, "Desc", 30)).isInstanceOf(ValidationException.class);
    }
}
