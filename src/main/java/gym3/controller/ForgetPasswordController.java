package gym3.controller;

import gym3.config.DatabaseConnectionManager;
import gym3.service.EmailNotificationService;
import gym3.util.DialogHelper;
import gym3.validator.EmailValidator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Random;
import java.util.ResourceBundle;

public class ForgetPasswordController implements Initializable {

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
    private TextField pass2;

    private int num;
    private String email2;

    private final EmailNotificationService emailNotificationService = new EmailNotificationService();
    private final EmailValidator emailValidator = new EmailValidator();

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
        otpps.setVisible(false);

        Random rand = new Random();
        num = rand.nextInt(9000) + 1000;

        String recipientEmail = email.getText() != null ? email.getText().trim() : "";
        email2 = recipientEmail;

        if (recipientEmail.isEmpty()) {
            DialogHelper.showError("Please Fill the Information");
            return;
        }

        if (emailValidator.isValid(recipientEmail)) {
            status2.setText("");
            emailNotificationService.sendOtp(recipientEmail, String.valueOf(num));

            otpps.setVisible(true);
            sendOtp.setVisible(false);
        } else {
            status2.setText("Email is not valid");
        }
    }

    @FXML
    private void conformOTP(ActionEvent event) {
        if (otpp.getText() == null || otpp.getText().trim().isEmpty()) {
            DialogHelper.showError("Please enter your OTP here");
            return;
        }

        try {
            int enteredOtp = Integer.parseInt(otpp.getText().trim());
            if (num == enteredOtp) {
                otpps.setVisible(false);
                newPassSet.setVisible(true);
            } else {
                status.setText("Invalid");
            }
        } catch (NumberFormatException e) {
            status.setText("Invalid");
        }
    }

    @FXML
    private void goBacktoLogin(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/forgetPassword.fxml"));
        Stage stage = new Stage();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
        sendotp.getScene().getWindow().hide();
    }

    @FXML
    private void backtoLogin(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/Login.fxml"));
        Stage stage = new Stage();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
        sendOtp.getScene().getWindow().hide();
    }

    @FXML
    public void newPassSave(ActionEvent event) {
        UserName();
    }

    public void UserName() {
        String newPasswordText = pass2.getText();
        if (newPasswordText == null || newPasswordText.trim().isEmpty()) {
            DialogHelper.showError("Password is empty");
            return;
        }

        String fetchSql = "SELECT username FROM `user` WHERE email = ?";
        String updateSql = "UPDATE `user` SET password = ? WHERE email = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            String username = null;

            try (PreparedStatement psFetch = con.prepareStatement(fetchSql)) {
                psFetch.setString(1, email2);
                try (ResultSet rs = psFetch.executeQuery()) {
                    if (rs.next()) {
                        username = rs.getString("username");
                    }
                }
            }

            if (username != null) {
                String hashedPassword = BCrypt.hashpw(newPasswordText, BCrypt.gensalt());
                try (PreparedStatement psUpdate = con.prepareStatement(updateSql)) {
                    psUpdate.setString(1, hashedPassword);
                    psUpdate.setString(2, email2);
                    psUpdate.executeUpdate();
                }

                DialogHelper.showInfo("New password is saved");
                emailNotificationService.sendPasswordUpdated(email2, username);

                Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/Login.fxml"));
                Stage stage = new Stage();
                Scene scene = new Scene(root);
                stage.setScene(scene);
                stage.show();
                sendotp.getScene().getWindow().hide();
            } else {
                DialogHelper.showError("User not found");
            }
        } catch (SQLException | IOException e) {
            DialogHelper.showError(e.getMessage());
        }
    }
}
