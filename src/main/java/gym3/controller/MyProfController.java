package gym3.controller;

import gym3.config.DatabaseConnectionManager;
import gym3.model.data;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class MyProfController implements Initializable {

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

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        gotosettings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        gotosettings.setOnMouseEntered(e -> gotosettings.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        gotosettings.setOnMouseExited(e -> gotosettings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));

        displayUserProfile();
    }

    @FXML
    private void gotosettings(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/AfterLogin.fxml"));
        Stage stage = new Stage();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
        MyProf.getScene().getWindow().hide();
    }

    public void displayUserProfile() {
        String userEmail = data.useremail;
        if (userEmail == null) {
            return;
        }

        usery.setText(userEmail);

        String sql = "SELECT username, password FROM `user` WHERE email = ?";
        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, userEmail);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String username = rs.getString("username");
                        String password = rs.getString("password");
                        userx.setText(username != null ? username.toUpperCase() : "");
                        userz.setText(password != null ? password : "");
                    }
                }
            }
        } catch (SQLException ignored) {
        }
    }

    public void displayUserName() {
        displayUserProfile();
    }

    public void displayUseremail() {
        if (data.useremail != null) {
            usery.setText(data.useremail);
        }
    }

    public void displayUserPassword() {
        displayUserProfile();
    }
}
