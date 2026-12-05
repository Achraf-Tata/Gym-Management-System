package gym3.controller;

import gym3.exception.ValidationException;
import gym3.util.SceneNavigator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;

import java.net.URL;
import java.util.ResourceBundle;

public class RecoveryAccountController implements Initializable {

    @FXML
    private AnchorPane recoveryAccount;
    @FXML
    private Button gotosettings;

    private final SceneNavigator sceneNavigator;

    public RecoveryAccountController(SceneNavigator sceneNavigator) {
        if (sceneNavigator == null) {
            throw new ValidationException("SceneNavigator cannot be null");
        }
        this.sceneNavigator = sceneNavigator;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    @FXML
    private void gotosettings(ActionEvent event) {
        sceneNavigator.navigateTo(gotosettings, "/gym3/view/AfterLogin.fxml", "Gym Management System");
    }
}
