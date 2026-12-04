package gym3.validator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class MemberValidatorTest {
    private static final LocalDate START = LocalDate.of(2026, 12, 1);
    private static final LocalDate END = START.plusDays(30);
    private final MemberValidator validator = new MemberValidator();

    @Test
    void acceptsValidMemberDetails() {
        ValidationResult result = validateDates(START, END);

        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrorMessage()).isEmpty();
        assertThat(result.getErrorMessages()).isEmpty();
    }

    @Test
    void collectsMissingFieldsWithoutAddingADateOrderError() {
        ValidationResult result = validator.validate(
                "wrong email", " ", "", "North", null, "Female", "Morning", null, null, " ");

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrorMessages()).containsExactly(
                "A valid email address is required.",
                "Member ID is required.",
                "Member name is required.",
                "Member phone is required.",
                "Start date is required.",
                "End date is required.",
                "Member status is required.");
        assertThat(result.getErrorMessage()).isEqualTo("A valid email address is required.");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsMembershipsThatDoNotLastAtLeastOneDay(int endOffset) {
        ValidationResult result = validateDates(START, START.plusDays(endOffset));

        assertThat(result.getErrorMessages()).containsExactly("End date must be after start date.");
    }

    @Test
    void acceptsAnAdditionalRuleAlongsideTheDefaultRules() {
        ValidationRule<MemberValidator.Form> idRule = form -> form.memberId().startsWith("GYM-")
                ? Optional.empty()
                : Optional.of("Member ID must start with GYM-.");
        var extended = new MemberValidator(List.of(idRule));

        ValidationResult result = extended.validate("wrong email", "M01", "Mina", "North", "0612345678",
                "Female", "Morning", START, END, "Due");

        assertThat(result.getErrorMessages()).containsExactly(
                "A valid email address is required.", "Member ID must start with GYM-.");
    }

    private ValidationResult validateDates(LocalDate start, LocalDate end) {
        return validator.validate("demo@example.com", "M01", "Mina", "North", "0612345678",
                "Female", "Morning", start, end, "Due");
    }
}
