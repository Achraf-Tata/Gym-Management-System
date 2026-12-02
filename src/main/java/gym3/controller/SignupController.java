package gym3.controller;

import gym3.exception.DatabaseException;
import gym3.model.SignupDTO;
import gym3.service.AuthService;
import gym3.util.DialogHelper;
import gym3.util.SceneNavigator;
import gym3.validator.EmailValidator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ResourceBundle;

public class SignupController implements Initializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(SignupController.class);

    private final AuthService authService = new AuthService();
    private final EmailValidator emailValidator = new EmailValidator();
    private final SceneNavigator sceneNavigator = new SceneNavigator();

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
    private void goBack(ActionEvent event) {
        sceneNavigator.navigateTo(gotologin, "/gym3/view/Login.fxml", "Login");
    }

    @FXML
    private void gotologin(ActionEvent event) {
        String accountName = username.getText().trim();
        String accountEmail = email.getText().trim();
        String accountPassword = password.getText();

        if (accountName.isEmpty() || accountEmail.isEmpty() || accountPassword.isBlank()) {
            status.setText("Please fill in all fields.");
            return;
        }
        if (!emailValidator.isValid(accountEmail)) {
            status.setText("Enter a valid email address.");
            return;
        }

        try {
            if (!authService.register(new SignupDTO(accountName, accountEmail, accountPassword))) {
                status.setText("Email already exists.");
                return;
            }
        } catch (DatabaseException e) {
            LOGGER.error("Could not save a signup account", e);
            status.setText("Could not create the account. Check your database connection.");
            return;
        }

        status.setText("");
        DialogHelper.showInfo("Account created successfully.");

        goBack(event);
    }
}
