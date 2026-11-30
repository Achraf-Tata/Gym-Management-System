/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package gym3.controller;

import gym3.model.data;
import gym3.service.AuthService;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import java.util.regex.Pattern;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * FXML Controller class
 *
 * @author ASUS
 */
public class LoginController implements Initializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginController.class);
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9._]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);

    private final AuthService authService = new AuthService();

    @FXML
    private TextField email;
    @FXML
    private PasswordField password;
    @FXML
    private Button doLogin;

    @FXML
    private Label status;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        doLogin.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        doLogin.setOnMouseEntered(e -> doLogin.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));
        doLogin.setOnMouseExited(e -> doLogin.setStyle("-fx-background-color: black; -fx-text-fill: white;"));
        
    }

    @FXML
    private void doLogin(ActionEvent event) {
        String accountEmail = email.getText().trim();
        String accountPassword = password.getText();

        if (accountEmail.isEmpty() || accountPassword.isEmpty()) {
            status.setText("Enter email and password.");
            return;
        }
        if (!EMAIL_PATTERN.matcher(accountEmail).matches()) {
            status.setText("Enter a valid email address.");
            return;
        }

        try {
            if (!authService.authenticate(accountEmail, accountPassword)) {
                status.setText("Incorrect email or password.");
                return;
            }
        } catch (SQLException e) {
            LOGGER.warn("Could not authenticate against the configured database", e);
            status.setText("Database unavailable.");
            return;
        }

        data.useremail = accountEmail;
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/AfterLogin.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(root));

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Welcome");
            alert.showAndWait();

            stage.show();
            doLogin.getScene().getWindow().hide();
        } catch (IOException e) {
            data.useremail = null;
            LOGGER.error("Could not open the dashboard after login", e);
            status.setText("Dashboard unavailable.");
        }
    }

    @FXML
    private void gotosignup(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/Signup.fxml"));

        Stage stage = new Stage();
        Scene scene = new Scene(root);

        stage.setScene(scene);
        stage.show();
        doLogin.getScene().getWindow().hide();
    }

    @FXML
    private void gotoforgetpassword(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/forgetPassword.fxml"));

        Stage stage = new Stage();
        Scene scene = new Scene(root);

        stage.setScene(scene);
        stage.show();
        doLogin.getScene().getWindow().hide();
    }

}
