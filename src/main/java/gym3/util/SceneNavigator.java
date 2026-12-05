package gym3.util;

import gym3.config.ServiceFactory;
import gym3.exception.ValidationException;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Callback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;

public class SceneNavigator {

    public static final String APP_STYLESHEET = "/gym3/view/styles/app.css";
    public static final double DEFAULT_WIDTH = 1240.0;
    public static final double DEFAULT_HEIGHT = 720.0;
    public static final double MIN_WIDTH = 980.0;
    public static final double MIN_HEIGHT = 640.0;

    private static final Logger LOGGER = LoggerFactory.getLogger(SceneNavigator.class);

    private final Callback<Class<?>, Object> controllerFactory;

    public SceneNavigator() {
        this(controllerClass -> new ServiceFactory().createController(controllerClass));
    }

    public SceneNavigator(Callback<Class<?>, Object> controllerFactory) {
        if (controllerFactory == null) {
            throw new ValidationException("Controller factory cannot be null");
        }
        this.controllerFactory = controllerFactory;
    }

    public static void applyStylesheet(Scene scene) {
        if (scene == null) {
            return;
        }
        URL stylesheet = SceneNavigator.class.getResource(APP_STYLESHEET);
        if (stylesheet != null) {
            String url = stylesheet.toExternalForm();
            if (!scene.getStylesheets().contains(url)) {
                scene.getStylesheets().add(url);
            }
        }
    }

    public static void initializeStage(Stage stage, Parent root, String title) {
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        double width = Math.max(MIN_WIDTH, Math.min(DEFAULT_WIDTH, bounds.getWidth() * 0.94));
        double height = Math.max(MIN_HEIGHT, Math.min(DEFAULT_HEIGHT, bounds.getHeight() * 0.92));

        Scene scene = new Scene(root, width, height);
        applyStylesheet(scene);

        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);
        if (title != null && !title.isEmpty()) {
            stage.setTitle(title);
        }
        stage.setScene(scene);
        stage.centerOnScreen();
    }

    public void navigateTo(Node sourceNode, String fxmlPath) {
        navigateTo(sourceNode, fxmlPath, null);
    }

    public void navigateTo(Node sourceNode, String fxmlPath, String title) {
        Parent root = loadView(fxmlPath);

        Stage existingStage = findExistingStage(sourceNode);
        if (existingStage != null && existingStage.getScene() != null) {
            Scene existingScene = existingStage.getScene();
            applyStylesheet(existingScene);
            existingScene.setRoot(root);
            if (title != null && !title.isEmpty()) {
                existingStage.setTitle(title);
            }
            return;
        }

        Stage stage = existingStage != null ? existingStage : new Stage();
        initializeStage(stage, root, title);
        if (!stage.isShowing()) {
            stage.show();
        }
    }

    private Stage findExistingStage(Node sourceNode) {
        if (sourceNode != null && sourceNode.getScene() != null) {
            Window window = sourceNode.getScene().getWindow();
            if (window instanceof Stage existingStage) {
                return existingStage;
            }
        }
        return null;
    }

    public FXMLLoader createLoader(String fxmlPath) {
        if (fxmlPath == null || fxmlPath.isBlank()) {
            throw new ValidationException("FXML path cannot be null or blank");
        }

        URL resource = getClass().getResource(fxmlPath);
        if (resource == null) {
            throw new IllegalStateException("FXML resource not found: " + fxmlPath);
        }

        FXMLLoader loader = new FXMLLoader(resource);
        loader.setControllerFactory(controllerFactory);
        return loader;
    }

    public Parent loadView(String fxmlPath) {
        FXMLLoader loader = createLoader(fxmlPath);
        try {
            return loader.load();
        } catch (IOException e) {
            LOGGER.error("Failed to load view: {}", fxmlPath, e);
            throw new IllegalStateException("Failed to load view: " + fxmlPath, e);
        }
    }
}
