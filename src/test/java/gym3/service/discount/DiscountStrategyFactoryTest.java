package gym3.service.discount;

import gym3.exception.ValidationException;
import gym3.model.payment.DiscountType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiscountStrategyFactoryTest {

    private final DiscountStrategyFactory factory = new DiscountStrategyFactory();

    @Test
    void resolvesAllDefaultDiscountTypes() {
        assertThat(factory.getStrategy(DiscountType.NONE)).isInstanceOf(NoDiscount.class);
        assertThat(factory.getStrategy(DiscountType.STUDENT)).isInstanceOf(StudentDiscount.class);
        assertThat(factory.getStrategy(DiscountType.ANNUAL_PREPAY)).isInstanceOf(AnnualPrepayDiscount.class);
        assertThat(factory.getStrategy(DiscountType.VIP)).isInstanceOf(VIPDiscount.class);
        assertThat(factory.getStrategy(null)).isInstanceOf(NoDiscount.class);

        assertThat(factory.getSupportedTypes()).containsExactlyInAnyOrder(DiscountType.values());
        assertThat(factory.getAvailableStrategies()).hasSize(4);
    }

    @Test
    void allowsRegisteringCustomStrategyWithoutModifyingFactory() {
        DiscountStrategy seasonalVip = new DiscountStrategy() {
            @Override
            public double apply(double baseAmount) {
                return Math.max(0.0, baseAmount * 0.70);
            }

            @Override
            public String getName() {
                return "Seasonal VIP (30%)";
            }

            @Override
            public double getDiscountPercentage() {
                return 30.0;
            }
        };

        factory.registerStrategy(DiscountType.VIP, seasonalVip);

        DiscountStrategy resolved = factory.getStrategy(DiscountType.VIP);
        assertThat(resolved.getName()).isEqualTo("Seasonal VIP (30%)");
        assertThat(resolved.apply(200.0)).isEqualTo(140.0);
    }

    @Test
    void rejectsNullTypeOrStrategyOnRegistration() {
        assertThatThrownBy(() -> factory.registerStrategy(null, new NoDiscount()))
                .isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> factory.registerStrategy(DiscountType.STUDENT, null))
                .isInstanceOf(ValidationException.class);
    }
}
