package gym3.controller;

import gym3.config.DatabaseConnectionManager;
import gym3.model.data;
import gym3.util.DialogHelper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class DeleteAccountController implements Initializable {

    @FXML
    private StackPane deleteAccount;
    @FXML
    private Button gotosettings;
    @FXML
    private Button DeleteProf;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        DeleteProf.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        DeleteProf.setOnMouseEntered(e -> DeleteProf.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        DeleteProf.setOnMouseExited(e -> DeleteProf.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));

        gotosettings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        gotosettings.setOnMouseEntered(e -> gotosettings.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        gotosettings.setOnMouseExited(e -> gotosettings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));
    }

    @FXML
    private void gotosettings(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/AfterLogin.fxml"));

        Stage stage = new Stage();
        Scene scene = new Scene(root);

        stage.setTitle("Recovery Account");
        stage.setScene(scene);
        stage.show();
        deleteAccount.getScene().getWindow().hide();
    }

    @FXML
    private void DeleteProf(ActionEvent event) {
        String user = data.useremail;

        if (DialogHelper.confirm("Are you sure you want to delete user: '" + user + "'")) {
            String sql = "DELETE FROM `user` WHERE email = ?";
            try {
                Connection con = DatabaseConnectionManager.getInstance().getConnection();
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, user);
                    ps.executeUpdate();
                }

                DialogHelper.showInfo("Successfully Deleted");

                Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/Login.fxml"));
                Stage stage = new Stage();
                Scene scene = new Scene(root);
                stage.setScene(scene);
                stage.show();
                deleteAccount.getScene().getWindow().hide();
            } catch (SQLException | IOException e) {
                DialogHelper.showError(e.getMessage());
            }
        } else {
            DialogHelper.showInfo("Delete Cancelled");
        }
    }
}
