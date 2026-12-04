package gym3.validator;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class EmailValidatorTest {

    private final EmailValidator validator = new EmailValidator();

    @ParameterizedTest
    @ValueSource(strings = {
            "coach@gym.com",
            "  member.name+tag@sub.example.org  ",
            "ADMIN_1@GYM3.IO",
            "a@b.co"
    })
    void acceptsValidEmailAddresses(String email) {
        assertThat(validator.isValid(email)).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "plainaddress",
            "@missinglocal.com",
            "user@",
            "user@nodomain",
            "user@domain.c",
            "user@domain.toolongtld",
            "user name@domain.com"
    })
    void rejectsMissingOrMalformedEmailAddresses(String email) {
        assertThat(validator.isValid(email)).isFalse();
    }
}
