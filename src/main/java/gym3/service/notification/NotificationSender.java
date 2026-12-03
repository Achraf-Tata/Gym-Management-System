package gym3.service.notification;

public interface NotificationSender {

    boolean send(String recipient, String subject, String body);
}
