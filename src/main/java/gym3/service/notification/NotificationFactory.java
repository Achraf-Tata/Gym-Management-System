package gym3.service.notification;

import gym3.exception.ValidationException;
import gym3.service.EmailNotificationService;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public class NotificationFactory {

    private final Map<NotificationChannel, Supplier<NotificationSender>> creators = new EnumMap<>(NotificationChannel.class);

    public NotificationFactory() {
        creators.put(NotificationChannel.EMAIL, EmailNotificationService::new);
        creators.put(NotificationChannel.CONSOLE, ConsoleNotificationSender::new);
    }

    public NotificationSender create(NotificationChannel channel) {
        if (channel == null) {
            throw new ValidationException("Notification channel cannot be null");
        }
        Supplier<NotificationSender> creator = creators.get(channel);
        if (creator == null) {
            throw new ValidationException("Unsupported notification channel: " + channel);
        }
        return creator.get();
    }
}
