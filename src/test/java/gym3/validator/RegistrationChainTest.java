package gym3.validator;

import gym3.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegistrationChainTest {
    private final MemberValidator validator = new MemberValidator();

    @Test
    void invalidFieldsStopBeforeTheDatabaseLookupAndPriceCalculation() {
        assertThatThrownBy(() -> validator.registrationPrice(form("bad-email"), email -> {
            throw new AssertionError("Lookup should not run for an invalid email");
        }, this::unexpectedPrice)).isInstanceOf(ValidationException.class).hasMessageContaining("email");
    }

    @Test
    void duplicateEmailStopsBeforePriceAndInvalidPriceIsRejected() {
        assertThatThrownBy(() -> validator.registrationPrice(form("t@example.com"), email -> true,
                this::unexpectedPrice)).isInstanceOf(ValidationException.class).hasMessageContaining("already registered");
        assertThatThrownBy(() -> validator.registrationPrice(form("t@example.com"), email -> false,
                () -> Double.POSITIVE_INFINITY)).isInstanceOf(ValidationException.class).hasMessageContaining("finite");
        assertThat(validator.registrationPrice(form("t@example.com"), email -> false, () -> 150)).isEqualTo(150);
    }

    private double unexpectedPrice() {
        throw new AssertionError("Price calculation should not run");
    }

    private MemberValidator.Form form(String email) {
        return new MemberValidator.Form(email, "M-1", "Taylor", "North", "0123456789", "Others",
                "Morning", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), "Due");
    }
}
