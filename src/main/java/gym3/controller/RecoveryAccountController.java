package gym3.controller;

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

    private final SceneNavigator sceneNavigator = new SceneNavigator();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        gotosettings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        gotosettings.setOnMouseEntered(e -> gotosettings.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        gotosettings.setOnMouseExited(e -> gotosettings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));
    }

    @FXML
    private void gotosettings(ActionEvent event) {
        sceneNavigator.navigateTo(gotosettings, "/gym3/view/AfterLogin.fxml", "Gym Management System");
    }
}
