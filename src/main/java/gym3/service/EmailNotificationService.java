package gym3.service;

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

public class EmailNotificationService {

    private final String fromEmail;
    private final String emailPassword;
    private final String smtpHost;
    private final String smtpPort;

    public EmailNotificationService() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) {
                props.load(input);
            }
        } catch (Exception ignored) {
        }

        this.fromEmail = props.getProperty("mail.from", "javatesbot1@gmail.com");
        this.emailPassword = props.getProperty("mail.password", "zfgcaacakmiguvox");
        this.smtpHost = props.getProperty("mail.smtp.host", "smtp.gmail.com");
        this.smtpPort = props.getProperty("mail.smtp.port", "587");
    }

    public void sendEmail(String recipientEmail, String subject, String body) {
        if (recipientEmail == null || recipientEmail.trim().isEmpty()) {
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", smtpPort);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, emailPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email to " + recipientEmail, e);
        }
    }

    public void sendPaymentConfirmation(String recipientEmail, String memberName) {
        String subject = "Payment received";
        String body = "Dear " + memberName + ",\n\nYour payment has been received. Thank you for your membership.\n\nRegards,\nThe Fitness Club";
        sendEmail(recipientEmail, subject, body);
    }
}
