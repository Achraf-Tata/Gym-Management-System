package gym3.service.discount;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class DiscountStrategyTest {

    @ParameterizedTest
    @CsvSource({
            "1000.0, 1000.0, 900.0, 850.0, 800.0",
            "1500.0, 1500.0, 1350.0, 1275.0, 1200.0",
            "0.0, 0.0, 0.0, 0.0, 0.0",
            "-100.0, 0.0, 0.0, 0.0, 0.0"
    })
    void appliesExpectedDiscountPercentagesAndClampsNegativesToZero(
            double baseAmount,
            double expectedNone,
            double expectedStudent,
            double expectedAnnual,
            double expectedVip) {
        assertThat(new NoDiscount().apply(baseAmount)).isCloseTo(expectedNone, within(0.001));
        assertThat(new StudentDiscount().apply(baseAmount)).isCloseTo(expectedStudent, within(0.001));
        assertThat(new AnnualPrepayDiscount().apply(baseAmount)).isCloseTo(expectedAnnual, within(0.001));
        assertThat(new VIPDiscount().apply(baseAmount)).isCloseTo(expectedVip, within(0.001));
    }

    @Test
    void exposesNamesAndDiscountPercentages() {
        DiscountStrategy none = new NoDiscount();
        assertThat(none.getName()).isEqualTo("No Discount");
        assertThat(none.getDiscountPercentage()).isEqualTo(0.0);

        DiscountStrategy student = new StudentDiscount();
        assertThat(student.getName()).contains("Student");
        assertThat(student.getDiscountPercentage()).isEqualTo(10.0);

        DiscountStrategy annual = new AnnualPrepayDiscount();
        assertThat(annual.getName()).contains("Annual Prepay");
        assertThat(annual.getDiscountPercentage()).isEqualTo(15.0);

        DiscountStrategy vip = new VIPDiscount();
        assertThat(vip.getName()).contains("VIP");
        assertThat(vip.getDiscountPercentage()).isEqualTo(20.0);
    }
}
