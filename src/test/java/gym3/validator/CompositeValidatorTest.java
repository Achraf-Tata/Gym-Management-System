package gym3.validator;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CompositeValidatorTest {
    @Test
    void keepsAllErrorsFromNestedGroupsInOrder() {
        ValidationRule<String> required = new NonEmptyRule("Name");
        ValidationRule<String> length = text -> text.length() >= 2
                ? Optional.empty() : Optional.of("Name is too short.");
        ValidationRule<String> alwaysValid = text -> Optional.empty();
        CompositeValidator<String> inner = new CompositeValidator<>(List.of(alwaysValid, length));
        CompositeValidator<String> outer = new CompositeValidator<>(List.of(required, inner));

        assertThat(outer.validate("").getErrorMessages()).containsExactly("Name is required.", "Name is too short.");
        assertThat(outer.validate("Taylor").isValid()).isTrue();
    }

    @Test
    void acceptsAGroupAsAnExtraCoachCheck() {
        ValidationRule<CoachValidator.Form> name = new NonEmptyRule("Extra name check")
                .forField(CoachValidator.Form::name);
        ValidationRule<CoachValidator.Form> phone = new NonEmptyRule("Extra phone check")
                .forField(CoachValidator.Form::phone);
        var validator = new CoachValidator(List.of(new CompositeValidator<>(List.of(name, phone))));

        assertThat(validator.validate("C1", "", "North", "Female", "", "Active").getErrorMessages())
                .containsExactly("Coach name is required.", "Coach phone is required.",
                        "Extra name check is required.", "Extra phone check is required.");
    }
}
