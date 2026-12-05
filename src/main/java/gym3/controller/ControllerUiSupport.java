package gym3.controller;

import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.stage.*;
import org.slf4j.*;

import java.io.File;
import java.util.List;
import java.util.function.Function;

final class ControllerUiSupport {

    static final List<String> GENDERS = List.of("Male", "Female", "Others");

    private static final double PREVIEW_IMAGE_SIZE = 220.0;
    private static final Logger LOGGER = LoggerFactory.getLogger(ControllerUiSupport.class);

    private ControllerUiSupport() {
    }

    static <T> void applyStatusPillFactory(TableColumn<T, String> column) {
        if (column == null) {
            return;
        }
        column.setCellFactory(col -> new TableCell<>() {
            private final Label badge = new Label();

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isBlank()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                badge.setText(item);
                String normalized = item.trim().toLowerCase();
                String styleClass;
                if ("active".equals(normalized) || "paid".equals(normalized)) {
                    styleClass = "status-pill-positive";
                } else if ("due".equals(normalized)) {
                    styleClass = "status-pill-warning";
                } else {
                    styleClass = "status-pill-muted";
                }
                badge.getStyleClass().setAll("label", styleClass);
                setText(null);
                setGraphic(badge);
            }
        });
    }

    static String chooseImage(Node owner, ImageView targetImageView) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        Stage stage = (Stage) owner.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        if (file == null) {
            return null;
        }
        targetImageView.setImage(new Image(file.toURI().toString(),
                PREVIEW_IMAGE_SIZE, PREVIEW_IMAGE_SIZE, true, true, true));
        return file.getAbsolutePath().replace("\\", "\\\\");
    }

    static void loadPreviewImage(String path, ImageView targetView) {
        if (path != null && !path.isBlank()) {
            File file = new File(path.replace("\\\\", "\\"));
            if (file.exists() && file.isFile()) {
                try {
                    targetView.setImage(new Image(file.toURI().toString(),
                            PREVIEW_IMAGE_SIZE, PREVIEW_IMAGE_SIZE, true, true, true));
                    return;
                } catch (Exception e) {
                    LOGGER.warn("Failed to load preview image: {}", path, e);
                }
            }
        }
        targetView.setImage(null);
    }

    static <Row, Model> Model selectedModel(TableView<Row> table, Function<Row, Model> extractor) {
        Row row = table.getSelectionModel().getSelectedItem();
        return row == null ? null : extractor.apply(row);
    }

    static <T> T selectedValue(ComboBox<T> comboBox) {
        return comboBox.getSelectionModel().getSelectedItem();
    }

    static String selectedOrEmpty(ComboBox<String> comboBox) {
        String selected = selectedValue(comboBox);
        return selected != null ? selected : "";
    }
}
