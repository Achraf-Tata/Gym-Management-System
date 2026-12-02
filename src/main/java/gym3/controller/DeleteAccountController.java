package gym3.controller;

import gym3.exception.DatabaseException;
import gym3.service.UserProfileService;
import gym3.model.data;
import gym3.util.DialogHelper;
import gym3.util.SceneNavigator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.util.ResourceBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeleteAccountController implements Initializable {
    private static final Logger LOG = LoggerFactory.getLogger(DeleteAccountController.class);

    @FXML
    private StackPane deleteAccount;
    @FXML
    private Button gotosettings;
    @FXML
    private Button DeleteProf;

    private final UserProfileService profiles = new UserProfileService();
    private final SceneNavigator sceneNavigator = new SceneNavigator();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        DeleteProf.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        DeleteProf.setOnMouseEntered(e -> DeleteProf.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        DeleteProf.setOnMouseExited(e -> DeleteProf.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));

        gotosettings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        gotosettings.setOnMouseEntered(e -> gotosettings.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        gotosettings.setOnMouseExited(e -> gotosettings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));
    }

    @FXML
    private void gotosettings(ActionEvent event) {
        sceneNavigator.navigateTo(gotosettings, "/gym3/view/AfterLogin.fxml", "Gym Management System");
    }

    @FXML
    private void DeleteProf(ActionEvent event) {
        String email = data.useremail;
        if (!DialogHelper.confirm("Delete the account for " + email + "?")) {
            DialogHelper.showInfo("Delete cancelled.");
            return;
        }

        try {
            if (!profiles.deleteAccount(email)) {
                DialogHelper.showError("Account not found.");
                return;
            }
        } catch (DatabaseException e) {
            LOG.error("Could not delete the account", e);
            DialogHelper.showError("Could not delete the account. Try again.");
            return;
        }

        data.useremail = null;
        DialogHelper.showInfo("Account deleted.");
        sceneNavigator.navigateTo(DeleteProf, "/gym3/view/Login.fxml", "Login");
    }
}
