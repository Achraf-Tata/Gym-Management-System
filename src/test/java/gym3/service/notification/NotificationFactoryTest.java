package gym3.service.notification;

import gym3.exception.ValidationException;
import gym3.service.EmailNotificationService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NotificationFactoryTest {

    private final NotificationFactory factory = new NotificationFactory();

    @Test
    void createsSenderMatchingRequestedChannel() {
        NotificationSender emailSender = factory.create(NotificationChannel.EMAIL);
        NotificationSender consoleSender = factory.create(NotificationChannel.CONSOLE);

        assertThat(emailSender).isInstanceOf(EmailNotificationService.class);
        assertThat(consoleSender).isInstanceOf(ConsoleNotificationSender.class);
    }

    @Test
    void consoleSenderAcceptsValidRecipientsAndRejectsBlankOnes() {
        NotificationSender consoleSender = factory.create(NotificationChannel.CONSOLE);

        assertThat(consoleSender.send("member@gym.com", "Receipt", "Paid")).isTrue();
        assertThat(consoleSender.send("   ", "Receipt", "Paid")).isFalse();
        assertThat(consoleSender.send(null, "Receipt", "Paid")).isFalse();
    }

    @Test
    void rejectsNullChannel() {
        assertThatThrownBy(() -> factory.create(null))
                .isInstanceOf(ValidationException.class);
    }
}
