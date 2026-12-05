package gym3.controller;

import gym3.exception.ValidationException;
import gym3.model.domain.*;
import gym3.service.*;
import gym3.service.command.Command;
import gym3.util.*;
import gym3.viewmodel.CoachRow;
import javafx.collections.*;
import javafx.event.ActionEvent;
import javafx.fxml.*;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import org.slf4j.*;

import java.net.URL;
import java.util.*;
import java.util.function.Consumer;

public class CoachesController implements Initializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(CoachesController.class);

    @FXML
    private AnchorPane left_main;
    @FXML
    private TextField coaches_coachID;
    @FXML
    private TextField coaches_name;
    @FXML
    private TextArea coaches_address;
    @FXML
    private ComboBox<String> coaches_gender;
    @FXML
    private TextField coaches_phone;
    @FXML
    private ComboBox<String> coaches_status;
    @FXML
    private ImageView coach_image_view;
    @FXML
    private Label file_path;
    @FXML
    private TextField Gym_Coaches_Search;
    @FXML
    private TableView<CoachRow> coaches_table;
    @FXML
    private TableColumn<CoachRow, String> coaches_col_coachID;
    @FXML
    private TableColumn<CoachRow, String> coaches_col_name;
    @FXML
    private TableColumn<CoachRow, String> coaches_col_address;
    @FXML
    private TableColumn<CoachRow, String> coaches_col_gender;
    @FXML
    private TableColumn<CoachRow, String> coaches_col_phone;
    @FXML
    private TableColumn<CoachRow, String> coaches_col_status;

    private final CoachService coachService;
    private final ReportService reportService;
    private final ObservableList<CoachRow> coachListData = FXCollections.observableArrayList();
    private Consumer<Command> commandExecutor = Command::execute;
    private String selectedPhotoPath = "";

    public CoachesController(CoachService coachService, ReportService reportService) {
        if (coachService == null || reportService == null) {
            throw new ValidationException("CoachesController dependencies cannot be null");
        }
        this.coachService = coachService;
        this.reportService = reportService;
    }

    public void setCommandExecutor(Consumer<Command> commandExecutor) {
        this.commandExecutor = commandExecutor != null ? commandExecutor : Command::execute;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        coaches_col_coachID.setCellValueFactory(cell -> cell.getValue().cellValue(Coach::coachId));
        coaches_col_name.setCellValueFactory(cell -> cell.getValue().cellValue(Coach::name));
        coaches_col_address.setCellValueFactory(cell -> cell.getValue().cellValue(Coach::address));
        coaches_col_gender.setCellValueFactory(cell -> cell.getValue().cellValue(Coach::gender));
        coaches_col_phone.setCellValueFactory(cell -> cell.getValue().cellValue(Coach::phone));
        coaches_col_status.setCellValueFactory(cell -> cell.getValue().cellValue(Coach::status));
        ControllerUiSupport.applyStatusPillFactory(coaches_col_status);

        TableSearchHelper.bindSearch(Gym_Coaches_Search, coachListData, coaches_table,
                (row, query) -> coachService.matchesSearch(row.coach(), query));
        refresh();
    }

    public void refresh() {
        coaches_gender.setItems(FXCollections.observableArrayList(ControllerUiSupport.GENDERS));
        coaches_status.setItems(FXCollections.observableArrayList(
                Arrays.stream(CoachStatus.values()).map(CoachStatus::toDbValue).toList()));
        coachListData.setAll(coachService.findAll().stream().map(CoachRow::new).toList());
    }

    @FXML
    private void coaches_add(ActionEvent event) {
        String coachId = coaches_coachID.getText();
        try {
            coachService.addCoach(
                    coachId,
                    coaches_name.getText(),
                    coaches_address.getText(),
                    ControllerUiSupport.selectedOrEmpty(coaches_gender),
                    coaches_phone.getText(),
                    ControllerUiSupport.selectedOrEmpty(coaches_status),
                    selectedPhotoPath
            );
            DialogHelper.showInfo("Successfully Added");
            refresh();
            coaches_clear(event);
        } catch (Exception e) {
            LOGGER.error("Failed to save coach {}", coachId, e);
            DialogHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void coaches_update(ActionEvent event) {
        String coachId = coaches_coachID.getText();
        if (!DialogHelper.confirm("Are you sure you want to update Coach ID : '" + coachId + "'")) {
            DialogHelper.showInfo("Update cancelled");
            return;
        }
        try {
            coachService.updateCoach(
                    coachId,
                    coaches_name.getText(),
                    coaches_address.getText(),
                    ControllerUiSupport.selectedOrEmpty(coaches_gender),
                    coaches_phone.getText(),
                    ControllerUiSupport.selectedOrEmpty(coaches_status),
                    selectedPhotoPath
            );
            DialogHelper.showInfo("Successfully updated");
            refresh();
        } catch (Exception e) {
            LOGGER.error("Failed to update coach {}", coachId, e);
            DialogHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void coaches_delete(ActionEvent event) {
        String coachId = coaches_coachID.getText();
        if (coachId == null || coachId.trim().isEmpty()) {
            DialogHelper.showError("Please select a coach to delete.");
            return;
        }
        if (!DialogHelper.confirm("Are you sure you want to delete Coach ID : '" + coachId + "'")) {
            DialogHelper.showInfo("Delete cancelled");
            return;
        }
        try {
            commandExecutor.accept(coachService.deleteCoachCommand(coachId));
            DialogHelper.showInfo("Successfully Deleted");
            refresh();
            coaches_clear(event);
        } catch (Exception e) {
            LOGGER.error("Failed to delete coach {}", coachId, e);
            DialogHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void coaches_clear(ActionEvent event) {
        coaches_coachID.setText("");
        coaches_name.setText("");
        coaches_address.setText("");
        coaches_gender.getSelectionModel().clearSelection();
        coaches_phone.setText("");
        coaches_status.getSelectionModel().clearSelection();
        selectedPhotoPath = "";
        file_path.setText("No photo selected");
        coach_image_view.setImage(null);
    }

    @FXML
    public void coachesSelect() {
        Coach coach = ControllerUiSupport.selectedModel(coaches_table, CoachRow::coach);
        if (coach == null) {
            return;
        }
        coaches_coachID.setText(coach.coachId());
        coaches_name.setText(coach.name());
        coaches_address.setText(coach.address());
        coaches_phone.setText(coach.phone());
        coaches_gender.setValue(coach.gender());
        coaches_status.setValue(coach.status());
        selectedPhotoPath = coach.picture() != null ? coach.picture() : "";
        file_path.setText(selectedPhotoPath.isEmpty() ? "No photo selected" : selectedPhotoPath);
        ControllerUiSupport.loadPreviewImage(selectedPhotoPath, coach_image_view);
    }

    @FXML
    private void InsertImageCoach(ActionEvent event) {
        String path = ControllerUiSupport.chooseImage(left_main, coach_image_view);
        if (path != null) {
            selectedPhotoPath = path;
            file_path.setText(path);
        }
    }

    @FXML
    private void docoachesListDownload(ActionEvent event) {
        try {
            reportService.generateCoachListReport();
        } catch (Exception e) {
            LOGGER.error("Failed to generate coach list report", e);
            DialogHelper.showError("Failed to generate coach report: " + e.getMessage());
        }
    }
}
