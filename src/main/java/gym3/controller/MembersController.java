package gym3.controller;

import gym3.exception.ValidationException;
import gym3.model.domain.*;
import gym3.service.*;
import gym3.service.command.Command;
import gym3.util.*;
import gym3.viewmodel.*;
import javafx.collections.*;
import javafx.event.ActionEvent;
import javafx.fxml.*;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import org.slf4j.*;

import java.net.URL;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Consumer;

public class MembersController implements Initializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(MembersController.class);

    @FXML
    private AnchorPane left_main2;
    @FXML
    private TextField members_email;
    @FXML
    private TextField members_memberid;
    @FXML
    private TextField members_name;
    @FXML
    private TextArea members_address;
    @FXML
    private TextField members_phone;
    @FXML
    private ComboBox<String> members_gender;
    @FXML
    private ComboBox<String> members_status;
    @FXML
    private ComboBox<String> members_schedule;
    @FXML
    private DatePicker members_startDate;
    @FXML
    private DatePicker members_endDate;
    @FXML
    private ImageView member_image_view;
    @FXML
    private TextField Gym_member_search;
    @FXML
    private TableView<MemberRow> members_table;
    @FXML
    private TableColumn<MemberRow, String> member_col_email;
    @FXML
    private TableColumn<MemberRow, String> member_col_memberid;
    @FXML
    private TableColumn<MemberRow, String> member_col_name;
    @FXML
    private TableColumn<MemberRow, String> member_col_address;
    @FXML
    private TableColumn<MemberRow, String> member_col_phone;
    @FXML
    private TableColumn<MemberRow, String> member_col_gender;
    @FXML
    private TableColumn<MemberRow, String> member_col_schedule;
    @FXML
    private TableColumn<MemberRow, String> member_col_startDate;
    @FXML
    private TableColumn<MemberRow, String> member_col_endDate;
    @FXML
    private TableColumn<MemberRow, String> member_col_price;
    @FXML
    private TableColumn<MemberRow, String> member_col_status;
    @FXML
    private TableColumn<MemberRow, String> member_col_lifecycle;
    @FXML
    private Button revertMemberButton;
    @FXML
    private CheckBox addon_trainer;
    @FXML
    private CheckBox addon_locker;
    @FXML
    private CheckBox addon_nutrition;
    @FXML
    private CheckBox addon_bundle;

    private final MemberService memberService;
    private final ReportService reportService;
    private final ObservableList<MemberRow> memberListData = FXCollections.observableArrayList();
    private final DraftCaretaker memberDraft = new DraftCaretaker();
    private Consumer<Command> commandExecutor = Command::execute;
    private String selectedPhotoPath = "";

    public MembersController(MemberService memberService, ReportService reportService) {
        if (memberService == null || reportService == null) {
            throw new ValidationException("MembersController dependencies cannot be null");
        }
        this.memberService = memberService;
        this.reportService = reportService;
    }

    public void setCommandExecutor(Consumer<Command> commandExecutor) {
        this.commandExecutor = commandExecutor != null ? commandExecutor : Command::execute;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        member_col_email.setCellValueFactory(cell -> cell.getValue().cellValue(Member::email));
        member_col_memberid.setCellValueFactory(cell -> cell.getValue().cellValue(Member::memberId));
        member_col_name.setCellValueFactory(cell -> cell.getValue().cellValue(Member::name));
        member_col_address.setCellValueFactory(cell -> cell.getValue().cellValue(Member::address));
        member_col_phone.setCellValueFactory(cell -> cell.getValue().cellValue(Member::phone));
        member_col_gender.setCellValueFactory(cell -> cell.getValue().cellValue(Member::gender));
        member_col_schedule.setCellValueFactory(cell -> cell.getValue().cellValue(Member::schedule));
        member_col_startDate.setCellValueFactory(cell -> cell.getValue().cellValue(Member::startDate));
        member_col_endDate.setCellValueFactory(cell -> cell.getValue().cellValue(Member::endDate));
        member_col_price.setCellValueFactory(cell -> cell.getValue().cellValue(Member::price));
        member_col_status.setCellValueFactory(cell -> cell.getValue().cellValue(Member::status));
        member_col_lifecycle.setCellValueFactory(cell -> cell.getValue().cellValue(
                member -> member.membershipStateOn(LocalDate.now()).label()));
        ControllerUiSupport.applyStatusPillFactory(member_col_status);

        members_gender.setItems(FXCollections.observableArrayList(ControllerUiSupport.GENDERS));
        members_schedule.setItems(FXCollections.observableArrayList(
                Arrays.stream(Schedule.values()).map(Schedule::toDbValue).toList()));
        members_status.setItems(FXCollections.observableArrayList(
                Arrays.stream(MemberStatus.values()).map(MemberStatus::toDbValue).toList()));

        TableSearchHelper.bindSearch(Gym_member_search, memberListData, members_table,
                (row, query) -> memberService.matchesMemberSearch(row.member(), query));
    }

    public void refresh() {
        memberListData.setAll(memberService.findAll().stream().map(MemberRow::new).toList());
    }

    @FXML
    public void memberSelect() {
        Member member = ControllerUiSupport.selectedModel(members_table, MemberRow::member);
        if (member == null) {
            return;
        }
        rememberMemberDraft(member);
        populateMemberForm(member);
    }

    private void populateMemberForm(Member member) {
        members_email.setText(member.email());
        members_memberid.setText(member.memberId());
        members_name.setText(member.name());
        members_address.setText(member.address());
        members_phone.setText(member.phone());
        members_startDate.setValue(member.startDate());
        members_endDate.setValue(member.endDate());
        members_gender.setValue(member.gender());
        members_status.setValue(member.status());
        members_schedule.setValue(member.schedule());
        selectedPhotoPath = member.picture() != null ? member.picture() : "";
        member_image_view.setImage(null);
        ControllerUiSupport.loadPreviewImage(selectedPhotoPath, member_image_view);
    }

    private void rememberMemberDraft(Member member) {
        memberDraft.clear();
        memberDraft.remember(member);
        revertMemberButton.setDisable(false);
    }

    @FXML
    private void revertMemberDraft() {
        memberDraft.restore().ifPresent(member -> {
            populateMemberForm(member);
            rememberMemberDraft(member);
        });
    }

    @FXML
    private void members_add(ActionEvent event) {
        String memberId = members_memberid.getText();
        try {
            Command command = memberService.addMemberCommand(
                    members_email.getText(),
                    memberId,
                    members_name.getText(),
                    members_address.getText(),
                    members_phone.getText(),
                    ControllerUiSupport.selectedOrEmpty(members_gender),
                    ControllerUiSupport.selectedOrEmpty(members_schedule),
                    members_startDate.getValue(),
                    members_endDate.getValue(),
                    ControllerUiSupport.selectedOrEmpty(members_status),
                    selectedPhotoPath,
                    selectedAddOns()
            );
            commandExecutor.accept(command);
            DialogHelper.showInfo("Successfully Added");
            refresh();
            members_clear(event);
        } catch (Exception e) {
            LOGGER.error("Failed to save member {}", memberId, e);
            DialogHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void members_update(ActionEvent event) {
        String memberId = members_memberid.getText();
        if (!DialogHelper.confirm("Are you sure you want to update member ID : '" + memberId + "'")) {
            revertMemberDraft();
            DialogHelper.showInfo("Update cancelled");
            return;
        }
        try {
            Command command = memberService.updateMemberCommand(
                    members_email.getText(),
                    memberId,
                    members_name.getText(),
                    members_address.getText(),
                    members_phone.getText(),
                    ControllerUiSupport.selectedOrEmpty(members_gender),
                    ControllerUiSupport.selectedOrEmpty(members_schedule),
                    members_startDate.getValue(),
                    members_endDate.getValue(),
                    ControllerUiSupport.selectedOrEmpty(members_status),
                    selectedPhotoPath,
                    selectedAddOns()
            );
            commandExecutor.accept(command);
            DialogHelper.showInfo("Successfully updated");
            refresh();
            memberListData.stream().map(MemberRow::member)
                    .filter(member -> member.memberId().equals(memberId))
                    .findFirst().ifPresent(this::rememberMemberDraft);
        } catch (Exception e) {
            LOGGER.error("Failed to update member {}", memberId, e);
            DialogHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void members_delete(ActionEvent event) {
        String memberId = members_memberid.getText();
        if (memberId == null || memberId.trim().isEmpty()) {
            DialogHelper.showError("Please select a member to delete.");
            return;
        }
        if (!DialogHelper.confirm("Are you sure you want to delete member ID : '" + memberId + "'")) {
            DialogHelper.showInfo("Delete cancelled");
            return;
        }
        try {
            commandExecutor.accept(memberService.deleteMemberCommand(memberId));
            DialogHelper.showInfo("Successfully deleted");
            refresh();
            members_clear(event);
        } catch (Exception e) {
            LOGGER.error("Failed to delete member {}", memberId, e);
            DialogHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void members_clear(ActionEvent event) {
        memberDraft.clear();
        revertMemberButton.setDisable(true);
        members_email.setText("");
        members_memberid.setText("");
        members_name.setText("");
        members_address.setText("");
        members_phone.setText("");
        members_endDate.setValue(null);
        members_startDate.setValue(null);
        members_status.getSelectionModel().clearSelection();
        members_gender.getSelectionModel().clearSelection();
        members_schedule.getSelectionModel().clearSelection();
        selectedPhotoPath = "";
        member_image_view.setImage(null);
        clearAddOns();
    }

    private MemberService.MembershipAddOns selectedAddOns() {
        return new MemberService.MembershipAddOns(
                addon_trainer != null && addon_trainer.isSelected(),
                addon_locker != null && addon_locker.isSelected(),
                addon_nutrition != null && addon_nutrition.isSelected(),
                addon_bundle != null && addon_bundle.isSelected()
        );
    }

    private void clearAddOns() {
        if (addon_trainer != null) {
            addon_trainer.setSelected(false);
        }
        if (addon_locker != null) {
            addon_locker.setSelected(false);
        }
        if (addon_nutrition != null) {
            addon_nutrition.setSelected(false);
        }
        if (addon_bundle != null) {
            addon_bundle.setSelected(false);
        }
    }

    @FXML
    private void InsertImageMember(ActionEvent event) {
        String path = ControllerUiSupport.chooseImage(left_main2, member_image_view);
        if (path != null) {
            selectedPhotoPath = path;
        }
    }

    @FXML
    private void domemberListDownload(ActionEvent event) {
        try {
            reportService.generateMemberListReport();
        } catch (Exception e) {
            LOGGER.error("Failed to generate member list report", e);
            DialogHelper.showError("Failed to generate member report: " + e.getMessage());
        }
    }
}
