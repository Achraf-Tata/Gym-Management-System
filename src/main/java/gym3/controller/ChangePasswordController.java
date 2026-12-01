package gym3.controller;

import gym3.service.AuthService;
import gym3.model.data;
import gym3.util.DialogHelper;
import gym3.util.SceneNavigator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.AnchorPane;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

    private final AuthService authService = new AuthService();
    private final SceneNavigator sceneNavigator = new SceneNavigator();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        goToSettings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        goToSettings.setOnMouseEntered(e -> goToSettings.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        goToSettings.setOnMouseExited(e -> goToSettings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));

        PassChange.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        PassChange.setOnMouseEntered(e -> PassChange.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        PassChange.setOnMouseExited(e -> PassChange.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));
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
        } catch (SQLException | IllegalStateException e) {
            LOG.warn("Could not change the account password", e);
            DialogHelper.showError("Could not change the password. Try again.");
            return;
        }

        status.setText("");
        DialogHelper.showInfo("Password updated successfully.");
        goToSettings(event);
    }
}
