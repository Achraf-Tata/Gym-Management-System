package gym3.controller;

import gym3.exception.*;
import gym3.model.data;
import gym3.service.AuthService;
import gym3.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.*;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import org.slf4j.*;

import java.net.URL;
import java.util.ResourceBundle;

public class ChangePasswordController implements Initializable {
    private static final Logger LOG = LoggerFactory.getLogger(ChangePasswordController.class);

    @FXML
    private AnchorPane changePassword;
    @FXML
    private Button goToSettings;
    @FXML
    private PasswordField oldPass;
    @FXML
    private PasswordField newPass;
    @FXML
    private Button PassChange;
    @FXML
    private Label status;

    private final AuthService authService;
    private final SceneNavigator sceneNavigator;

    public ChangePasswordController(AuthService authService, SceneNavigator sceneNavigator) {
        if (authService == null || sceneNavigator == null) {
            throw new ValidationException("ChangePasswordController dependencies cannot be null");
        }
        this.authService = authService;
        this.sceneNavigator = sceneNavigator;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    @FXML
    private void goToSettings(ActionEvent event) {
        sceneNavigator.navigateTo(goToSettings, "/gym3/view/AfterLogin.fxml", "Gym Management System");
    }

    @FXML
    private void PassChange(ActionEvent event) {
        String currentPassword = oldPass.getText();
        String newPassword = newPass.getText();
        if (currentPassword.isEmpty() || newPassword.isBlank()) {
            status.setText("Enter your current and new passwords.");
            return;
        }
        if (currentPassword.equals(newPassword)) {
            status.setText("Choose a different new password.");
            return;
        }

        try {
            if (!authService.changePassword(data.useremail, currentPassword, newPassword)) {
                status.setText("Current password does not match.");
                return;
            }
        } catch (DatabaseException e) {
            LOG.error("Could not change the account password", e);
            DialogHelper.showError("Could not change the password. Try again.");
            return;
        }

        status.setText("");
        DialogHelper.showInfo("Password updated successfully.");
        goToSettings(event);
    }
}
