package gym3.controller;

import gym3.exception.*;
import gym3.model.data;
import gym3.model.domain.GymAccount;
import gym3.service.UserProfileService;
import gym3.util.SceneNavigator;
import javafx.event.ActionEvent;
import javafx.fxml.*;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import org.slf4j.*;

import java.net.URL;
import java.util.*;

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

    private final UserProfileService profiles;
    private final SceneNavigator sceneNavigator;

    public MyProfController(UserProfileService profiles, SceneNavigator sceneNavigator) {
        if (profiles == null || sceneNavigator == null) {
            throw new ValidationException("MyProfController dependencies cannot be null");
        }
        this.profiles = profiles;
        this.sceneNavigator = sceneNavigator;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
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
