package gym3.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class SceneNavigator {

    public void navigateTo(Node sourceNode, String fxmlPath) {
        navigateTo(sourceNode, fxmlPath, null);
    }

    public void navigateTo(Node sourceNode, String fxmlPath, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = new Stage();
            Scene scene = new Scene(root);

            if (title != null && !title.isEmpty()) {
                stage.setTitle(title);
            }
            stage.setScene(scene);
            stage.show();

            if (sourceNode != null && sourceNode.getScene() != null && sourceNode.getScene().getWindow() != null) {
                sourceNode.getScene().getWindow().hide();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load view: " + fxmlPath, e);
        }
    }
}
