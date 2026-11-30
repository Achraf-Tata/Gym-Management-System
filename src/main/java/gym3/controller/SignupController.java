package gym3.controller;

import gym3.service.AuthService;
import gym3.service.EmailNotificationService;
import gym3.util.DialogHelper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import java.util.regex.Pattern;

public class SignupController implements Initializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(SignupController.class);
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9._]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);

    private final AuthService authService = new AuthService();
    private final EmailNotificationService emailNotificationService = new EmailNotificationService();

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

    @Override
    public void initialize(URL url, ResourceBundle rb) {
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
        DialogHelper.showInfo("Account created successfully.");

        emailNotificationService.sendWelcome(accountEmail, accountName);
        goBack(event);
    }
}
