package gym3.controller;

import gym3.exception.ValidationException;
import gym3.model.data;
import gym3.model.domain.GymAccount;
import gym3.service.UserProfileService;
import gym3.util.SceneNavigator;
import javafx.event.ActionEvent;
import javafx.fxml.*;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

public class SettingsController implements Initializable {

    @FXML
    private Label accountName;
    @FXML
    private Button myProf;

    private final UserProfileService userProfileService;
    private final SceneNavigator sceneNavigator;

    public SettingsController(UserProfileService userProfileService, SceneNavigator sceneNavigator) {
        if (userProfileService == null || sceneNavigator == null) {
            throw new ValidationException("SettingsController dependencies cannot be null");
        }
        this.userProfileService = userProfileService;
        this.sceneNavigator = sceneNavigator;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refresh();
    }

    public void refresh() {
        userProfileService.findProfile(data.useremail)
                .map(GymAccount::getDisplayName)
                .map(String::toUpperCase)
                .ifPresent(accountName::setText);
    }

    @FXML
    private void myProf(ActionEvent event) {
        sceneNavigator.navigateTo(myProf, "/gym3/view/MyProf.fxml", "My Profile");
    }

    @FXML
    private void changePass(ActionEvent event) {
        sceneNavigator.navigateTo(myProf, "/gym3/view/changePassword.fxml", "Change Password");
    }

    @FXML
    private void recoveryAccount(ActionEvent event) {
        sceneNavigator.navigateTo(myProf, "/gym3/view/recoveryAccount.fxml", "Recovery Account");
    }

    @FXML
    private void deleteAccount(ActionEvent event) {
        sceneNavigator.navigateTo(myProf, "/gym3/view/deleteAccount.fxml", "Delete Account");
    }
}
