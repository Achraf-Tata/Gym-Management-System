/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package gym3.controller;

import gym3.service.AuthService;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Properties;
import java.util.ResourceBundle;
import java.util.regex.Pattern;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * FXML Controller class
 *
 * @author ASUS
 */
public class SignupController implements Initializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(SignupController.class);
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9._]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);

    private final AuthService authService = new AuthService();

    @FXML
    private Button goBack;
    @FXML
    private Button gotologin;
    @FXML
    private TextField email;
    @FXML
    private PasswordField password;
    @FXML
    private TextField username;
    @FXML
    private Label status;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO

        goBack.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        goBack.setOnMouseEntered(e -> goBack.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        goBack.setOnMouseExited(e -> goBack.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));

        gotologin.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        gotologin.setOnMouseEntered(e -> gotologin.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        gotologin.setOnMouseExited(e -> gotologin.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));
    }

    @FXML
    private void goBack(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/Login.fxml"));

        Stage stage = new Stage();
        Scene scene = new Scene(root);

        stage.setScene(scene);
        stage.show();
        gotologin.getScene().getWindow().hide();
    }

    @FXML
    private void gotologin(ActionEvent event) throws IOException {
        String accountName = username.getText().trim();
        String accountEmail = email.getText().trim();
        String accountPassword = password.getText();

        if (accountName.isEmpty() || accountEmail.isEmpty() || accountPassword.isBlank()) {
            status.setText("Please fill in all fields.");
            return;
        }
        if (!EMAIL_PATTERN.matcher(accountEmail).matches()) {
            status.setText("Enter a valid email address.");
            return;
        }

        try {
            if (!authService.register(accountName, accountEmail, accountPassword)) {
                status.setText("Email already exists.");
                return;
            }
        } catch (SQLException e) {
            LOGGER.warn("Could not save a signup account", e);
            status.setText("Could not create the account. Check your database connection.");
            return;
        }

        status.setText("");
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("Account created successfully.");
        alert.showAndWait();

        sendWelcomeEmail(accountName, accountEmail);
        goBack(event);
    }

    private void sendWelcomeEmail(String accountName, String accountEmail) {
        String sender = System.getenv("GYM_SMTP_USER");
        String senderPassword = System.getenv("GYM_SMTP_PASSWORD");
        if (sender == null || sender.isBlank() || senderPassword == null || senderPassword.isBlank()) {
            return;
        }

        Properties properties = new Properties();
        properties.setProperty("mail.smtp.auth", "true");
        properties.setProperty("mail.smtp.starttls.enable", "true");
        properties.setProperty("mail.smtp.host", "smtp.gmail.com");
        properties.setProperty("mail.smtp.port", "587");
        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(sender, senderPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(sender));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(accountEmail));
            message.setSubject("Welcome to Arnob's Project - TestBot2");
            message.setText("Dear " + accountName + ",\n\n"
                    + "I would like to extend a warm welcome to Arnob's project on behalf of Testbot2. "
                    + "My name is TestBot2, and I am here to assist you in any way I can.\n\n"
                    + "Thank you\n\nBest regards,\nTestBot2");
            Transport.send(message);
        } catch (MessagingException e) {
            LOGGER.warn("The signup account was saved, but its welcome email could not be sent", e);
        }
    }
}
