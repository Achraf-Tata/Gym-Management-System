package gym3;

import gym3.config.DatabaseConnectionManager;
import gym3.config.ServiceFactory;
import gym3.util.SceneNavigator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

public class GYM3 extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        ServiceFactory serviceFactory = new ServiceFactory();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/gym3/view/Login.fxml"));
        loader.setControllerFactory(serviceFactory::createController);
        Parent root = loader.load();

        SceneNavigator.initializeStage(stage, root, "Gym Management System");
        stage.show();
    }

    @Override
    public void stop() {
        DatabaseConnectionManager.getInstance().closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
