package gym3.validator;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CoachValidatorTest {
    @Test
    void collectsMissingFieldsInTheirExistingOrder() {
        ValidationResult result = new CoachValidator().validate(
                "C01", " ", null, "Female", "0612345678", " ");

        assertThat(result.getErrorMessages()).containsExactly(
                "Coach name is required.", "Coach address is required.", "Coach status is required.");
        assertThat(result.getErrorMessage()).isEqualTo("Coach name is required.");
    }

    @Test
    void canApplyAnotherRuleToAnOtherwiseValidCoach() {
        ValidationRule<CoachValidator.Form> idRule = form -> form.coachId().startsWith("STAFF-")
                ? Optional.empty()
                : Optional.of("Coach ID must start with STAFF-.");
        var validator = new CoachValidator(List.of(idRule));

        assertThat(validator.validate("C01", "Mina", "North", "Female", "0612345678", "Active")
                .getErrorMessages()).containsExactly("Coach ID must start with STAFF-.");
        assertThat(validator.validate("STAFF-01", "Mina", "North", "Female", "0612345678", "Active")
                .isValid()).isTrue();
    }
}
