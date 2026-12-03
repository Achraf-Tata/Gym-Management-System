package gym3.service.notification;

import gym3.util.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConsoleNotificationSender implements NotificationSender {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConsoleNotificationSender.class);

    @Override
    public boolean send(String recipient, String subject, String body) {
        if (ValidationUtils.isBlank(recipient)) {
            return false;
        }
        LOGGER.info("Notification -> To: {} | Subject: {} | Body: {}", recipient, subject, body);
        return true;
    }
}
