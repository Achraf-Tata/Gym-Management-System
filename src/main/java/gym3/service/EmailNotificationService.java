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

    private Session createSession() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", smtpAuth);
        props.put("mail.smtp.starttls.enable", startTls);
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", smtpPort);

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
        String subject = "Welcome";
        String body = "your varification code is " + otpCode;
        return sendEmail(recipientEmail, subject, body);
    }

    @Override
    public boolean sendWelcome(String recipientEmail, String accountName) {
        String subject = "Welcome to Arnob's Project - TestBot2";
        String body = "Dear " + accountName + ",\n\n"
                + "I would like to extend a warm welcome to Arnob's project on behalf of Testbot2. "
                + "My name is TestBot2, and I am here to assist you in any way I can.\n\n"
                + "Thank you\n\nBest regards,\nTestBot2";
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
        String body = "Dear " + username + ",\n\n"
                + "I am writing to confirm that your password has been successfully updated for your account.\n\n"
                + "If you did not make this change, please contact our customer support team immediately at javabot1@gmail.com to report any suspicious activity.\n\n"
                + "If you have any further questions or concerns, please do not hesitate to reach out to us. Thank you\n\n"
                + "Best regards,\njavabot1";
        return sendEmail(recipientEmail, subject, body);
    }
}
