package gym3.controller;

import gym3.exception.DatabaseException;
import gym3.model.data;
import gym3.model.domain.GymAccount;
import gym3.service.UserProfileService;
import gym3.util.SceneNavigator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;

import java.net.URL;
import java.util.Locale;
import java.util.ResourceBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MyProfController implements Initializable {
    private static final Logger LOG = LoggerFactory.getLogger(MyProfController.class);

    @FXML
    private Button gotosettings;
    @FXML
    private AnchorPane MyProf;
    @FXML
    private Label userx;
    @FXML
    private Label usery;
    @FXML
    private Label userz;

    private final UserProfileService profiles = new UserProfileService();
    private final SceneNavigator sceneNavigator = new SceneNavigator();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        gotosettings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        gotosettings.setOnMouseEntered(e -> gotosettings.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        gotosettings.setOnMouseExited(e -> gotosettings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));

        displayUserProfile();
    }

    @FXML
    private void gotosettings(ActionEvent event) {
        sceneNavigator.navigateTo(gotosettings, "/gym3/view/AfterLogin.fxml", "Gym Management System");
    }

    public void displayUserProfile() {
        userz.setText("Hidden");
        usery.setText(data.useremail);
        try {
            var profile = profiles.findProfile(data.useremail);
            userx.setText(profile.map(GymAccount::getDisplayName)
                    .map(name -> name.toUpperCase(Locale.ROOT))
                    .orElse("Account not found"));
        } catch (DatabaseException e) {
            LOG.error("Could not load the account profile", e);
            userx.setText("Profile unavailable");
        }
    }
}
