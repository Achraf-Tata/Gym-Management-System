package gym3.controller;

import gym3.exception.DatabaseException;
import gym3.exception.ValidationException;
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

import java.net.URL;
import java.util.ResourceBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginController implements Initializable {
    private static final Logger LOG = LoggerFactory.getLogger(LoginController.class);

    @FXML
    private TextField email;
    @FXML
    private PasswordField password;
    @FXML
    private Button doLogin;
    @FXML
    private Label status;

    private final EmailValidator emailValidator;
    private final AuthService authService;
    private final SceneNavigator sceneNavigator;

    public LoginController(AuthService authService, EmailValidator emailValidator, SceneNavigator sceneNavigator) {
        if (authService == null || emailValidator == null || sceneNavigator == null) {
            throw new ValidationException("LoginController dependencies cannot be null");
        }
        this.authService = authService;
        this.emailValidator = emailValidator;
        this.sceneNavigator = sceneNavigator;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    @FXML
    private void doLogin(ActionEvent event) {
        String emailText = email.getText() != null ? email.getText().trim() : "";
        String passwordText = password.getText() != null ? password.getText() : "";

        if (emailText.isEmpty() || passwordText.isEmpty()) {
            DialogHelper.showError("Please Fill the Information");
            return;
        }

        if (!emailValidator.isValid(emailText)) {
            status.setText("*Email is not valid");
            return;
        }

        status.setText("");

        boolean authenticated;
        try {
            authenticated = authService.authenticate(emailText, passwordText);
        } catch (DatabaseException e) {
            LOG.error("Could not authenticate with the configured database", e);
            DialogHelper.showError("Could not sign in. Check your database connection.");
            return;
        }
        if (authenticated) {
            DialogHelper.showInfo("Welcome");
            sceneNavigator.navigateTo(doLogin, "/gym3/view/AfterLogin.fxml", "Gym Management System");
        } else {
            DialogHelper.showError("Incorrect Information");
        }
    }

    @FXML
    private void gotosignup(ActionEvent event) {
        sceneNavigator.navigateTo(doLogin, "/gym3/view/Signup.fxml", "Signup");
    }

    @FXML
    private void gotoforgetpassword(ActionEvent event) {
        sceneNavigator.navigateTo(doLogin, "/gym3/view/forgetPassword.fxml", "Forget Password");
    }
}
