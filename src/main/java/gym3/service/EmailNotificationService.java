package gym3.service;

import gym3.service.notification.NotificationSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.InputStream;
import java.util.Properties;

public class EmailNotificationService implements NotificationSender {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailNotificationService.class);

    private final String fromEmail;
    private final String emailPassword;
    private final String smtpHost;
    private final String smtpPort;
    private final String smtpAuth;
    private final String startTls;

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

        this.fromEmail = (envUser != null && !envUser.isBlank())
                ? envUser
                : props.getProperty("mail.username", props.getProperty("mail.from", "javatesbot1@gmail.com"));

        this.emailPassword = (envPass != null && !envPass.isBlank())
                ? envPass
                : props.getProperty("mail.password", "");

        this.smtpHost = props.getProperty("mail.smtp.host", "smtp.gmail.com");
        this.smtpPort = props.getProperty("mail.smtp.port", "587");
        this.smtpAuth = props.getProperty("mail.smtp.auth", "true");
        this.startTls = props.getProperty("mail.smtp.starttls.enable", "true");
    }

    public EmailNotificationService(String fromEmail, String emailPassword, String smtpHost, String smtpPort) {
        this.fromEmail = fromEmail;
        this.emailPassword = emailPassword;
        this.smtpHost = smtpHost;
        this.smtpPort = smtpPort;
        this.smtpAuth = "true";
        this.startTls = "true";
    }

    private static final String SMTP_TIMEOUT_MS = "5000";

    private Session createSession() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", smtpAuth);
        props.put("mail.smtp.starttls.enable", startTls);
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", smtpPort);
        props.put("mail.smtp.connectiontimeout", SMTP_TIMEOUT_MS);
        props.put("mail.smtp.timeout", SMTP_TIMEOUT_MS);
        props.put("mail.smtp.writetimeout", SMTP_TIMEOUT_MS);

        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, emailPassword);
            }
        });
    }

    @Override
    public boolean send(String recipientEmail, String subject, String body) {
        return sendEmail(recipientEmail, subject, body);
    }

    public boolean sendEmail(String recipientEmail, String subject, String body) {
        if (recipientEmail == null || recipientEmail.trim().isEmpty()) {
            return false;
        }

        if (fromEmail == null || fromEmail.isBlank() || emailPassword == null || emailPassword.isBlank()) {
            LOGGER.warn("Email dispatch skipped: credentials are not configured");
            return false;
        }

        try {
            Session session = createSession();
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            LOGGER.warn("Failed to dispatch email to " + recipientEmail + ": " + e.getMessage());
            return false;
        }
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
