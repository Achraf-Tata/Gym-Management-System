package gym3.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class EmailNotificationServiceTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void skipsSendingWhenRecipientEmailIsBlank(String recipient) {
        EmailNotificationService service = new EmailNotificationService("bot@gym.com", "secret", "localhost", "587");

        assertThat(service.send(recipient, "Subject", "Body")).isFalse();
        assertThat(service.sendEmail(recipient, "Subject", "Body")).isFalse();
    }

    @Test
    void returnsFalseWithoutThrowingWhenCredentialsAreMissing() {
        EmailNotificationService missingPassword = new EmailNotificationService("bot@gym.com", "", "localhost", "587");
        EmailNotificationService missingSender = new EmailNotificationService(" ", "secret", "localhost", "587");

        assertThat(missingPassword.sendOtp("user@gym.com", "123456")).isFalse();
        assertThat(missingPassword.sendWelcome("user@gym.com", "Alex")).isFalse();
        assertThat(missingPassword.sendReceipt("user@gym.com", "Alex", 1500.0)).isFalse();
        assertThat(missingPassword.sendPaymentConfirmation("user@gym.com", "Alex")).isFalse();
        assertThat(missingSender.sendPasswordUpdated("user@gym.com", "Alex")).isFalse();
    }
}
