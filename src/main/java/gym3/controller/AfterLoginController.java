package gym3.controller;

import gym3.exception.ValidationException;
import gym3.model.data;
import gym3.model.domain.GymAccount;
import gym3.service.UserProfileService;
import gym3.service.command.*;
import gym3.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.*;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import org.slf4j.*;

import java.net.URL;
import java.time.LocalTime;
import java.util.*;

public class AfterLoginController implements Initializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(AfterLoginController.class);

    @FXML
    private Button doLogout;
    @FXML
    private Button undoButton;
    @FXML
    private Button dashboard;
    @FXML
    private Button coaches;
    @FXML
    private Button members;
    @FXML
    private Button payment;
    @FXML
    private Button Settings;
    @FXML
    private Label showTIme;
    @FXML
    private Label name;

    @FXML
    private AnchorPane dashboardTab;
    @FXML
    private AnchorPane coachesTab;
    @FXML
    private AnchorPane membersTab;
    @FXML
    private AnchorPane paymentTab;
    @FXML
    private AnchorPane settingsTab;

    @FXML
    private DashboardController dashboardTabController;
    @FXML
    private CoachesController coachesTabController;
    @FXML
    private MembersController membersTabController;
    @FXML
    private PaymentController paymentTabController;
    @FXML
    private SettingsController settingsTabController;

    private final UserProfileService userProfileService;
    private final SceneNavigator sceneNavigator;
    private final CommandHistory commandHistory = new CommandHistory();

    public AfterLoginController(UserProfileService userProfileService, SceneNavigator sceneNavigator) {
        if (userProfileService == null || sceneNavigator == null) {
            throw new ValidationException("AfterLoginController dependencies cannot be null");
        }
        this.userProfileService = userProfileService;
        this.sceneNavigator = sceneNavigator;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        coachesTabController.setCommandExecutor(this::executeCommand);
        membersTabController.setCommandExecutor(this::executeCommand);
        updateGreeting();
        displayUserName();
        setActiveNavButton(dashboard);
    }

    private void updateGreeting() {
        int hour = LocalTime.now().getHour();
        if (hour >= 5 && hour < 12) {
            showTIme.setText("Good Morning");
        } else if (hour >= 12 && hour < 18) {
            showTIme.setText("Good Afternoon");
        } else {
            showTIme.setText("Good Evening");
        }
    }

    private void displayUserName() {
        userProfileService.findProfile(data.useremail)
                .map(GymAccount::getDisplayName)
                .map(String::toUpperCase)
                .ifPresent(name::setText);
    }

    @FXML
    private void switch_form(ActionEvent event) {
        Object source = event.getSource();
        dashboardTab.setVisible(source == dashboard);
        coachesTab.setVisible(source == coaches);
        membersTab.setVisible(source == members);
        paymentTab.setVisible(source == payment);
        settingsTab.setVisible(source == Settings);

        if (source instanceof Button button) {
            setActiveNavButton(button);
        }

        if (source == dashboard) {
            dashboardTabController.refresh();
        } else if (source == coaches) {
            coachesTabController.refresh();
        } else if (source == members) {
            membersTabController.refresh();
        } else if (source == payment) {
            paymentTabController.refresh();
        } else if (source == Settings) {
            settingsTabController.refresh();
        }
    }

    private void setActiveNavButton(Button active) {
        for (Button button : List.of(dashboard, coaches, members, payment, Settings)) {
            button.getStyleClass().remove("nav-btn-active");
            if (button == active) {
                button.getStyleClass().add("nav-btn-active");
            }
        }
    }

    private void executeCommand(Command command) {
        commandHistory.execute(command);
        undoButton.setDisable(false);
    }

    @FXML
    private void undoLastOperation() {
        if (!commandHistory.canUndo()) {
            return;
        }
        try {
            commandHistory.undo();
            undoButton.setDisable(!commandHistory.canUndo());
            if (dashboardTab.isVisible()) {
                dashboardTabController.refresh();
            } else if (coachesTab.isVisible()) {
                coachesTabController.refresh();
            } else if (membersTab.isVisible()) {
                membersTabController.refresh();
            } else if (paymentTab.isVisible()) {
                paymentTabController.refresh();
            }
            DialogHelper.showInfo("Last operation undone.");
        } catch (Exception e) {
            LOGGER.error("Could not undo the last operation", e);
            DialogHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void doLogout(ActionEvent event) {
        if (DialogHelper.confirm("Are you sure you want to log out?")) {
            sceneNavigator.navigateTo(doLogout, "/gym3/view/Login.fxml", "Login");
        } else {
            DialogHelper.showInfo("Logout cancelled.");
        }
    }
}
