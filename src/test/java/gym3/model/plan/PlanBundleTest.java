package gym3.model.plan;

import gym3.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlanBundleTest {
    @Test
    void sumsNestedPricesAndUsesTheLongestDuration() {
        MembershipPlan monthly = new StandardPlan("Monthly", 100, "Monthly access", 30);
        MembershipPlan annual = new StandardPlan("Annual", 900, "Annual access", 365);
        PlanBundle pair = new PlanBundle("Pair", List.of(monthly, annual));
        PlanBundle family = new PlanBundle("Family", List.of(pair, monthly));

        monthly.setPrice(200);
        pair.setPrice(800);
        family.getItems().get(0).setPrice(700);

        assertThat(family.getPrice()).isEqualTo(1100);
        assertThat(family.getDurationDays()).isEqualTo(365);
        assertThat(family.getDescription()).isEqualTo("Monthly access + Annual access + Monthly access");
        assertThat(family.getItems().get(0).getPrice()).isEqualTo(1000);
    }

    @Test
    void supportsRegistryCopiesAndRejectsEmptyBundles() {
        PlanRegistry registry = new PlanRegistry();
        registry.registerPlan("PAIR", new PlanBundle("Pair", List.of(new StandardPlan(), new StandardPlan())));

        assertThat(registry.createPlan("PAIR", 2500).getPrice()).isEqualTo(2500);
        assertThat(registry.createPlan("PAIR").getPrice()).isEqualTo(3000);
        assertThatThrownBy(() -> new PlanBundle("Empty", List.of())).isInstanceOf(ValidationException.class);
    }
}
