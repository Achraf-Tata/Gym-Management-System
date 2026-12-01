package gym3.controller;

import gym3.service.PasswordResetService;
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
import javafx.scene.layout.AnchorPane;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ForgetPasswordController implements Initializable {
    private static final Logger LOG = LoggerFactory.getLogger(ForgetPasswordController.class);

    @FXML
    private AnchorPane sendotp;
    @FXML
    private AnchorPane sendOtp;
    @FXML
    private TextField email;
    @FXML
    private TextField otpp;
    @FXML
    private Label status;
    @FXML
    private AnchorPane otpps;
    @FXML
    private Button backtoLogin;
    @FXML
    private Button doSendOtp;
    @FXML
    private Button conformOTP;
    @FXML
    private Button goBacktoLogin;
    @FXML
    private Label status2;
    @FXML
    private AnchorPane newPassSet;
    @FXML
    private Button newPassSave;
    @FXML
    private PasswordField pass2;


    private final PasswordResetService passwordReset = new PasswordResetService();
    private final EmailValidator emailValidator = new EmailValidator();
    private final SceneNavigator sceneNavigator = new SceneNavigator();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        doSendOtp.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        doSendOtp.setOnMouseEntered(e -> doSendOtp.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        doSendOtp.setOnMouseExited(e -> doSendOtp.setStyle("-fx-background-color: black; -fx-text-fill: white;"));

        backtoLogin.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        backtoLogin.setOnMouseEntered(e -> backtoLogin.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        backtoLogin.setOnMouseExited(e -> backtoLogin.setStyle("-fx-background-color: black; -fx-text-fill: white;"));

        conformOTP.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        conformOTP.setOnMouseEntered(e -> conformOTP.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        conformOTP.setOnMouseExited(e -> conformOTP.setStyle("-fx-background-color: black; -fx-text-fill: white;"));

        goBacktoLogin.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        goBacktoLogin.setOnMouseEntered(e -> goBacktoLogin.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        goBacktoLogin.setOnMouseExited(e -> goBacktoLogin.setStyle("-fx-background-color: black; -fx-text-fill: white;"));

        newPassSave.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        newPassSave.setOnMouseEntered(e -> newPassSave.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        newPassSave.setOnMouseExited(e -> newPassSave.setStyle("-fx-background-color: black; -fx-text-fill: white;"));
    }

    @FXML
    private void doSendOtp(ActionEvent event) {
        String address = email.getText().trim();
        if (!emailValidator.isValid(address)) {
            status2.setText("Enter a valid email.");
            return;
        }

        try {
            switch (passwordReset.sendCode(address)) {
                case SENT -> {
                    status2.setText("");
                    status.setText("");
                    otpp.clear();
                    sendOtp.setVisible(false);
                    otpps.setVisible(true);
                }
                case ACCOUNT_NOT_FOUND -> status2.setText("Account not found.");
                case EMAIL_UNAVAILABLE -> DialogHelper.showError("Could not send a code. Check your email settings.");
            }
        } catch (SQLException e) {
            LOG.warn("Could not look up the account for password reset", e);
            DialogHelper.showError("Could not request a code. Check the database connection.");
        }
    }

    @FXML
    private void conformOTP(ActionEvent event) {
        if (!passwordReset.verifyCode(otpp.getText().trim())) {
            status.setText("Invalid or expired code.");
            return;
        }
        otpp.clear();
        otpps.setVisible(false);
        newPassSet.setVisible(true);
    }

    @FXML
    private void goBacktoLogin(ActionEvent event) {
        passwordReset.cancel();
        sceneNavigator.navigateTo(goBacktoLogin, "/gym3/view/forgetPassword.fxml", "Forget Password");
    }

    @FXML
    private void backtoLogin(ActionEvent event) {
        passwordReset.cancel();
        sceneNavigator.navigateTo(backtoLogin, "/gym3/view/Login.fxml", "Login");
    }

    @FXML
    public void newPassSave(ActionEvent event) {
        String newPassword = pass2.getText();
        if (newPassword.isBlank()) {
            DialogHelper.showError("Enter a new password.");
            return;
        }

        try {
            if (!passwordReset.resetPassword(newPassword)) {
                DialogHelper.showError("Request a new code to reset your password.");
                goBacktoLogin(event);
                return;
            }
        } catch (SQLException | IllegalStateException e) {
            LOG.warn("Could not reset the account password", e);
            DialogHelper.showError("Could not save the password. Try again.");
            return;
        }

        DialogHelper.showInfo("New password is saved.");
        sceneNavigator.navigateTo(newPassSave, "/gym3/view/Login.fxml", "Login");
    }
}
