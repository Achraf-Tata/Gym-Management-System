package gym3.service.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BCryptPasswordEncoderTest {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void encodesAndVerifiesValidPasswords() {
        String encoded = encoder.encode("StrongPass1!");

        assertThat(BCryptPasswordEncoder.isBcryptHash(encoded)).isTrue();
        assertThat(encoded).isNotEqualTo("StrongPass1!");
        assertThat(encoder.matches("StrongPass1!", encoded)).isTrue();
        assertThat(encoder.matches("WrongPass1!", encoded)).isFalse();
    }

    @Test
    void handlesNullEmptyAndMalformedInputsSafely() {
        assertThatThrownBy(() -> encoder.encode(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> encoder.encode("")).isInstanceOf(IllegalArgumentException.class);

        assertThat(encoder.matches(null, "$2a$10$abcdef")).isFalse();
        assertThat(encoder.matches("secret", null)).isFalse();
        assertThat(encoder.matches("secret", "plaintext")).isFalse();
        assertThat(encoder.matches("secret", "$2a$invalid-hash")).isFalse();
    }
}
