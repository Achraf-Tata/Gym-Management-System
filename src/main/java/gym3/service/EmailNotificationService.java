package gym3.service;

import gym3.adapter.JavaMailNotificationAdapter;
import gym3.service.notification.NotificationSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Properties;

public class EmailNotificationService implements NotificationSender {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailNotificationAdapter mailAdapter;

    public EmailNotificationService() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) {
                props.load(input);
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to load mail properties from application.properties", e);
        }

        String envUser = System.getenv("GYM_SMTP_USER");
        String envPass = System.getenv("GYM_SMTP_PASSWORD");

        String fromEmail = (envUser != null && !envUser.isBlank())
                ? envUser
                : props.getProperty("mail.username", props.getProperty("mail.from", ""));

        String emailPassword = (envPass != null && !envPass.isBlank())
                ? envPass
                : props.getProperty("mail.password", "");

        String smtpHost = props.getProperty("mail.smtp.host", "smtp.gmail.com");
        String smtpPort = props.getProperty("mail.smtp.port", "587");
        String smtpAuth = props.getProperty("mail.smtp.auth", "true");
        String startTls = props.getProperty("mail.smtp.starttls.enable", "true");

        this.mailAdapter = new JavaMailNotificationAdapter(
                fromEmail, emailPassword, smtpHost, smtpPort, smtpAuth, startTls);
    }

    public EmailNotificationService(String fromEmail, String emailPassword, String smtpHost, String smtpPort) {
        this.mailAdapter = new JavaMailNotificationAdapter(
                fromEmail, emailPassword, smtpHost, smtpPort, "true", "true");
    }

    @Override
    public boolean send(String recipientEmail, String subject, String body) {
        return sendEmail(recipientEmail, subject, body);
    }

    public boolean sendEmail(String recipientEmail, String subject, String body) {
        return mailAdapter.send(recipientEmail, subject, body);
    }

    @Override
    public boolean sendOtp(String recipientEmail, String otpCode) {
        String subject = "Verification Code";
        String body = "Your verification code is: " + otpCode;
        return sendEmail(recipientEmail, subject, body);
    }

    @Override
    public boolean sendWelcome(String recipientEmail, String accountName) {
        String subject = "Welcome to Gym Management System";
        String body = "Hello " + accountName + ",\n\n"
                + "Your Gym Management System account has been created successfully.\n\n"
                + "Best regards,\nThe Fitness Club";
        return sendEmail(recipientEmail, subject, body);
    }

    public boolean sendReceipt(String recipientEmail, String memberName, double amount) {
        String subject = "Payment received";
        String body = "Dear " + memberName + ",\n\n"
                + "Your payment of $" + amount + " has been received.\n\n"
                + "Thank you for your membership.\n\nBest regards,\nThe Fitness Club";
        return sendEmail(recipientEmail, subject, body);
    }

    @Override
    public boolean sendPaymentConfirmation(String recipientEmail, String memberName) {
        String subject = "Payment received";
        String body = "Dear " + memberName + ",\n\nYour payment has been received. Thank you for your membership.\n\nRegards,\nThe Fitness Club";
        return sendEmail(recipientEmail, subject, body);
    }

    @Override
    public boolean sendPasswordUpdated(String recipientEmail, String username) {
        String subject = "Password Successfully Updated";
        String body = "Hello " + username + ",\n\n"
                + "Your account password has been updated.\n"
                + "If you did not make this change, please contact an administrator immediately.\n\n"
                + "Best regards,\nThe Fitness Club";
        return sendEmail(recipientEmail, subject, body);
    }
}
