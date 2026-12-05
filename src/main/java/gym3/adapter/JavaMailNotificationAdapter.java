package gym3.adapter;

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
import java.util.Properties;

public class JavaMailNotificationAdapter implements NotificationSender {

    private static final Logger LOGGER = LoggerFactory.getLogger(JavaMailNotificationAdapter.class);
    private static final String SMTP_TIMEOUT_MS = "5000";

    private final String fromEmail;
    private final String emailPassword;
    private final String smtpHost;
    private final String smtpPort;
    private final String smtpAuth;
    private final String startTls;

    public JavaMailNotificationAdapter(String fromEmail, String emailPassword,
                                       String smtpHost, String smtpPort,
                                       String smtpAuth, String startTls) {
        this.fromEmail = fromEmail;
        this.emailPassword = emailPassword;
        this.smtpHost = smtpHost;
        this.smtpPort = smtpPort;
        this.smtpAuth = smtpAuth;
        this.startTls = startTls;
    }

    @Override
    public boolean send(String recipient, String subject, String body) {
        if (recipient == null || recipient.trim().isEmpty()) {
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
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            LOGGER.warn("Failed to dispatch email to {}: {}", recipient, e.getMessage());
            return false;
        }
    }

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
}
