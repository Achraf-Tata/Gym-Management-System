package gym3.util;

import gym3.exception.ValidationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValidationUtilsTest {
    @ParameterizedTest
    @CsvSource({
            ", false", "'  ', false", "Example+tag@Gym.com, true",
            "user@gym.c, false", "user@gym.toolong, false", "user.gym.com, false"
    })
    void checksEmailFormat(String value, boolean valid) {
        assertThat(ValidationUtils.isValidEmail(value)).isEqualTo(valid);
    }

    @ParameterizedTest
    @CsvSource({
            ", false", "123456, false", "1234567, true", "12345678901234567890, true",
            "123456789012345678901, false", "'+212 (6) 12-34', true", "123456X, false"
    })
    void checksPhoneLengthAndCharacters(String value, boolean valid) {
        assertThat(ValidationUtils.isValidPhone(value)).isEqualTo(valid);
    }

    @ParameterizedTest
    @CsvSource({
            ", false", "'', false", "' 0.01 ', true", "0, false", "-0.01, false",
            "NaN, false", "Infinity, false", "1e999, false", "text, false"
    })
    void requiresFinitePositiveNumbers(String value, boolean valid) {
        assertThat(ValidationUtils.isPositiveNumber(value)).isEqualTo(valid);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void identifiesAndRejectsBlankFields(String value) {
        assertThat(ValidationUtils.isBlank(value)).isTrue();
        assertThatThrownBy(() -> ValidationUtils.requireNonBlank(value, "Name"))
                .isInstanceOf(ValidationException.class)
                .hasMessage("Name is required.");
    }

    @ParameterizedTest
    @ValueSource(strings = {"Member", "  Member  "})
    void returnsTrimmedNonBlankFields(String value) {
        assertThat(ValidationUtils.isBlank(value)).isFalse();
        assertThat(ValidationUtils.requireNonBlank(value, "Name")).isEqualTo("Member");
    }
}
