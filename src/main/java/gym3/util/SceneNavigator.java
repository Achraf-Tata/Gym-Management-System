package gym3.util;

import gym3.exception.ValidationException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;

public class SceneNavigator {

    private static final Logger LOGGER = LoggerFactory.getLogger(SceneNavigator.class);

    public void navigateTo(Node sourceNode, String fxmlPath) {
        navigateTo(sourceNode, fxmlPath, null);
    }

    public void navigateTo(Node sourceNode, String fxmlPath, String title) {
        if (fxmlPath == null || fxmlPath.isBlank()) {
            throw new ValidationException("FXML path cannot be null or blank");
        }

        URL resource = getClass().getResource(fxmlPath);
        if (resource == null) {
            throw new IllegalStateException("FXML resource not found: " + fxmlPath);
        }

        try {
            Parent root = FXMLLoader.load(resource);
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
            LOGGER.error("Failed to load view: {}", fxmlPath, e);
            throw new IllegalStateException("Failed to load view: " + fxmlPath, e);
        }
    }
}
