package gym3.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public final class DialogHelper {

    private static final Logger LOGGER = LoggerFactory.getLogger(DialogHelper.class);

    private DialogHelper() {
    }

    public static void showError(String title, String message) {
        LOGGER.warn("Displaying error dialog - {}: {}", title, message);
        Alert alert = createAlert(Alert.AlertType.ERROR, resolveTitle(title, "Error Message"), message);
        alert.showAndWait();
    }

    public static void showError(String message) {
        showError("Error Message", message);
    }

    public static void showInfo(String title, String message) {
        Alert alert = createAlert(Alert.AlertType.INFORMATION, resolveTitle(title, "Information Message"), message);
        alert.showAndWait();
    }

    public static void showInfo(String message) {
        showInfo("Information Message", message);
    }

    public static boolean confirm(String title, String message) {
        Alert alert = createAlert(Alert.AlertType.CONFIRMATION, resolveTitle(title, "Confirmation Message"), message);
        return isConfirmed(alert.showAndWait());
    }

    public static boolean confirm(String message) {
        return confirm("Confirmation Message", message);
    }

    static String resolveTitle(String title, String fallbackTitle) {
        return title != null && !title.isBlank() ? title : fallbackTitle;
    }

    static boolean isConfirmed(Optional<ButtonType> option) {
        return option != null && option.isPresent() && ButtonType.OK.equals(option.get());
    }

    private static Alert createAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert;
    }
}
