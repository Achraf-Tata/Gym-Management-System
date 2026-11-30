package gym3.controller;

import gym3.config.DatabaseConnectionManager;
import gym3.model.data;
import gym3.service.EmailNotificationService;
import gym3.util.DialogHelper;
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
import java.util.ResourceBundle;

public class ChangePasswordController implements Initializable {

    @FXML
    private AnchorPane changePassword;
    @FXML
    private Button goToSettings;
    @FXML
    private TextField oldPass;
    @FXML
    private TextField newPass;
    @FXML
    private Button PassChange;
    @FXML
    private Label status;

    private final EmailNotificationService emailNotificationService = new EmailNotificationService();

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
    private void goToSettings(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/AfterLogin.fxml"));
        Stage stage = new Stage();
        Scene scene = new Scene(root);
        stage.setTitle("Gym Management System");
        stage.setScene(scene);
        stage.show();
        changePassword.getScene().getWindow().hide();
    }

    @FXML
    private void PassChange(ActionEvent event) {
        String enteredOldPass = oldPass.getText() != null ? oldPass.getText() : "";
        String enteredNewPass = newPass.getText() != null ? newPass.getText() : "";

        if (enteredOldPass.isEmpty() || enteredNewPass.isEmpty()) {
            status.setText("*Information required");
            return;
        }

        if (enteredOldPass.equals(enteredNewPass)) {
            status.setText("*Old password and new password can't be same");
            return;
        }

        String userEmail = data.useremail;
        String fetchSql = "SELECT username, password FROM `user` WHERE email = ?";
        String updateSql = "UPDATE `user` SET password = ? WHERE email = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            String storedPassword = null;
            String username = null;

            try (PreparedStatement psFetch = con.prepareStatement(fetchSql)) {
                psFetch.setString(1, userEmail);
                try (ResultSet rs = psFetch.executeQuery()) {
                    if (rs.next()) {
                        username = rs.getString("username");
                        storedPassword = rs.getString("password");
                    }
                }
            }

            if (storedPassword == null) {
                status.setText("User not found");
                return;
            }

            boolean matches = checkPassword(enteredOldPass, storedPassword);
            if (!matches) {
                status.setText("Old Password does not match");
                return;
            }

            String hashedNewPassword = BCrypt.hashpw(enteredNewPass, BCrypt.gensalt());
            try (PreparedStatement psUpdate = con.prepareStatement(updateSql)) {
                psUpdate.setString(1, hashedNewPassword);
                psUpdate.setString(2, userEmail);
                psUpdate.executeUpdate();
            }

            if (username != null) {
                emailNotificationService.sendPasswordUpdated(userEmail, username);
            }

            DialogHelper.showInfo("Successfully updated");

            Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/AfterLogin.fxml"));
            Stage stage = new Stage();
            Scene scene = new Scene(root);
            stage.setTitle("Gym Management System");
            stage.setScene(scene);
            stage.show();
            changePassword.getScene().getWindow().hide();
            status.setText("");

        } catch (SQLException | IOException e) {
            DialogHelper.showError(e.getMessage());
        }
    }

    private boolean checkPassword(String candidate, String storedPassword) {
        if (storedPassword == null) {
            return false;
        }
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            try {
                return BCrypt.checkpw(candidate, storedPassword);
            } catch (Exception ignored) {
            }
        }
        return storedPassword.equals(candidate);
    }
}
