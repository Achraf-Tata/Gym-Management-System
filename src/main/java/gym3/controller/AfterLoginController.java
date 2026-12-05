package gym3.controller;

import gym3.model.IncomeSummary;
import gym3.model.data;
import gym3.model.domain.Coach;
import gym3.model.domain.CoachStatus;
import gym3.model.domain.GymAccount;
import gym3.model.domain.Member;
import gym3.model.domain.MemberStatus;
import gym3.model.domain.Schedule;
import gym3.model.payment.DiscountType;
import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;
import gym3.service.BillingService;
import gym3.service.CoachService;
import gym3.service.MemberService;
import gym3.service.ReportService;
import gym3.service.UserProfileService;
import gym3.service.command.Command;
import gym3.service.command.CommandHistory;
import gym3.service.discount.DiscountStrategy;
import gym3.service.discount.DiscountStrategyFactory;
import gym3.service.payment.PaymentProcessorFactory;
import gym3.util.DialogHelper;
import gym3.util.SceneNavigator;
import gym3.util.TableSearchHelper;
import gym3.viewmodel.CoachRow;
import gym3.viewmodel.DraftCaretaker;
import gym3.viewmodel.MemberRow;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Function;

public class AfterLoginController implements Initializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(AfterLoginController.class);

    @FXML
    private Button doLogout;
    @FXML
    private Button undoButton;
    @FXML
    private Button dashboard;
    @FXML
    private Button coaches;
    @FXML
    private Button members;
    @FXML
    private Button payment;
    @FXML
    private AnchorPane dashboard_form;
    @FXML
    private AnchorPane coach_form;
    @FXML
    private AnchorPane member_form;
    @FXML
    private AnchorPane payment_form;
    @FXML
    private Label DC;
    @FXML
    private Label DT;
    @FXML
    private Label DM;
    @FXML
    private AreaChart<String, Number> dashboardChart;
    @FXML
    private Label name;
    @FXML
    private Button coaches_delete;
    @FXML
    private Button coaches_clear;
    @FXML
    private Button coaches_add;
    @FXML
    private Button coaches_update;
    @FXML
    private TextField coaches_coachID;
    @FXML
    private TextField coaches_name;
    @FXML
    private TextField coaches_phone;
    @FXML
    private ComboBox<String> coaches_gender;
    @FXML
    private ComboBox<String> coaches_status;
    @FXML
    private TextArea coaches_address;
    @FXML
    private Button coachesListDownload;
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
    private Button members_update;
    @FXML
    private Button members_delete;
    @FXML
    private Button members_clear;
    @FXML
    private Button revertMemberButton;
    @FXML
    private Button members_add;
    @FXML
    private TextField members_email;
    @FXML
    private TextField members_memberid;
    @FXML
    private TextField members_name;
    @FXML
    private TextField members_phone;
    @FXML
    private TextArea members_address;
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
    private Button memberListDownload;
    @FXML
    private TableView<MemberRow> payment_table;
    @FXML
    private TableColumn<MemberRow, String> payment_col_email;
    @FXML
    private TableColumn<MemberRow, String> payment_col_memberid;
    @FXML
    private TableColumn<MemberRow, String> payment_col_name;
    @FXML
    private TableColumn<MemberRow, String> payment_col_startDate;
    @FXML
    private TableColumn<MemberRow, String> payment_col_endDate;
    @FXML
    private TableColumn<MemberRow, String> payment_col_status;
    @FXML
    private Button payFull;
    @FXML
    private ComboBox<String> payment_memberid;
    @FXML
    private ComboBox<String> payment_name;
    @FXML
    private ComboBox<PaymentMethod> payment_method;
    @FXML
    private ComboBox<DiscountStrategy> payment_discount;
    @FXML
    private TextField payment_amount;
    @FXML
    private Label payment_total;
    @FXML
    private Label payment_change;
    @FXML
    private Button Settings;
    @FXML
    private AnchorPane settings_form;
    @FXML
    private Label accountName;
    @FXML
    private Button myProf;
    @FXML
    private Button changePass;
    @FXML
    private Button recoveryAccount;
    @FXML
    private Button deleteAccount;
    @FXML
    private Label showTIme;
    @FXML
    private ImageView coach_image_view;
    @FXML
    private Button InsertImageCoach;
    @FXML
    private AnchorPane left_main;
    @FXML
    private Label file_path;
    @FXML
    private Button InsertImageMember;
    @FXML
    private ImageView member_image_view;
    @FXML
    private AnchorPane left_main2;
    @FXML
    private ImageView payment_image_view;
    @FXML
    private TextField payment_Search;
    @FXML
    private TextField Gym_member_search;
    @FXML
    private TextField Gym_Coaches_Search;

    private static final List<String> GENDERS = List.of("Male", "Female", "Others");

    private final CoachService coachService = new CoachService();
    private final MemberService memberService = new MemberService();
    private final UserProfileService userProfileService = new UserProfileService();
    private final SceneNavigator sceneNavigator = new SceneNavigator();
    private final ReportService reportService = new ReportService();
    private final PaymentProcessorFactory processorFactory = new PaymentProcessorFactory();
    private final DiscountStrategyFactory discountFactory = new DiscountStrategyFactory();
    private final BillingService billingService = new BillingService();
    private final CommandHistory commandHistory = new CommandHistory();

    private final ObservableList<CoachRow> coachListData = FXCollections.observableArrayList();
    private final ObservableList<MemberRow> memberListData = FXCollections.observableArrayList();
    private final ObservableList<MemberRow> paymentDataList = FXCollections.observableArrayList();
    private final DraftCaretaker memberDraft = new DraftCaretaker();
    private String memberPicture = "";

    private double baseTotalPrice;
    private double totalPrice;
    private double amount;
    private double change;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        updateGreeting();
        refreshDashboard();
        displayUserName();

        coachesGenderList();
        coachesStatusList();
        showCoachData();

        memberGenderList();
        memberStatus();
        memberSchedule();
        showMemberData();

        initializePaymentSelectors();
        payment_memberid();
        payment_name();
        showPaymentData();

        TableSearchHelper.bindSearch(Gym_Coaches_Search, coachListData, coaches_table,
                (row, query) -> coachService.matchesSearch(row.coach(), query));
        TableSearchHelper.bindSearch(Gym_member_search, memberListData, members_table,
                (row, query) -> memberService.matchesMemberSearch(row.member(), query));
        TableSearchHelper.bindSearch(payment_Search, paymentDataList, payment_table,
                (row, query) -> memberService.matchesPaymentSearch(row.member(), query));

        applyNavHoverStyle(dashboard, coaches, members, payment, Settings);
    }

    private void updateGreeting() {
        int hour = LocalTime.now().getHour();
        if (hour >= 5 && hour < 12) {
            showTIme.setText("Good Morning");
        } else if (hour >= 12 && hour < 18) {
            showTIme.setText("Good Afternoon");
        } else if (hour >= 18) {
            showTIme.setText("Good Evening");
        }
    }

    private void applyNavHoverStyle(Button... buttons) {
        for (Button button : buttons) {
            button.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
            button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
            button.setOnMouseExited(e -> button.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));
        }
    }

    private void initializePaymentSelectors() {
        if (payment_method != null) {
            payment_method.setItems(FXCollections.observableArrayList(processorFactory.getSupportedMethods()));
            payment_method.setValue(PaymentMethod.CASH);
        }
        if (payment_discount != null) {
            payment_discount.setItems(FXCollections.observableArrayList(discountFactory.getAvailableStrategies()));
            payment_discount.setConverter(new StringConverter<>() {
                @Override
                public String toString(DiscountStrategy strategy) {
                    return strategy != null ? strategy.getName() : "";
                }

                @Override
                public DiscountStrategy fromString(String string) {
                    return null;
                }
            });
            payment_discount.setValue(discountFactory.getStrategy(DiscountType.NONE));
        }
    }

    @FXML
    private void doLogout(ActionEvent event) {
        if (DialogHelper.confirm("Are you sure you want to log out?")) {
            sceneNavigator.navigateTo(doLogout, "/gym3/view/Login.fxml", "Login");
        } else {
            DialogHelper.showInfo("Logout cancelled.");
        }
    }

    @FXML
    private void switch_form(ActionEvent event) {
        Object source = event.getSource();
        dashboard_form.setVisible(source == dashboard);
        coach_form.setVisible(source == coaches);
        member_form.setVisible(source == members);
        payment_form.setVisible(source == payment);
        settings_form.setVisible(source == Settings);

        if (source == dashboard) {
            refreshDashboard();
        } else if (source == coaches) {
            coachesGenderList();
            coachesStatusList();
            showCoachData();
        } else if (source == members) {
            memberGenderList();
            memberStatus();
            memberSchedule();
            showMemberData();
        } else if (source == payment) {
            payment_memberid();
            payment_name();
            showPaymentData();
        } else if (source == Settings) {
            updateProfileLabel(accountName);
        }
    }

    private void refreshDashboard() {
        DC();
        DM();
        DT();
        dahsboardChart();
    }

    public void displayUserName() {
        updateProfileLabel(name);
    }

    private void updateProfileLabel(Label targetLabel) {
        userProfileService.findProfile(data.useremail)
                .map(GymAccount::getDisplayName)
                .map(String::toUpperCase)
                .ifPresent(targetLabel::setText);
    }

    public void coachesGenderList() {
        coaches_gender.setItems(FXCollections.observableArrayList(GENDERS));
    }

    public void coachesStatusList() {
        coaches_status.setItems(FXCollections.observableArrayList(
                Arrays.stream(CoachStatus.values()).map(CoachStatus::toDbValue).toList()));
    }

    public void showCoachData() {
        coachListData.setAll(coachService.findAll().stream().map(CoachRow::new).toList());
        coaches_col_coachID.setCellValueFactory(cell -> cell.getValue().cellValue(Coach::coachId));
        coaches_col_name.setCellValueFactory(cell -> cell.getValue().cellValue(Coach::name));
        coaches_col_address.setCellValueFactory(cell -> cell.getValue().cellValue(Coach::address));
        coaches_col_gender.setCellValueFactory(cell -> cell.getValue().cellValue(Coach::gender));
        coaches_col_phone.setCellValueFactory(cell -> cell.getValue().cellValue(Coach::phone));
        coaches_col_status.setCellValueFactory(cell -> cell.getValue().cellValue(Coach::status));
    }

    @FXML
    private void coaches_add(ActionEvent event) {
        String coachid = coaches_coachID.getText();
        try {
            coachService.addCoach(
                    coachid,
                    coaches_name.getText(),
                    coaches_address.getText(),
                    selectedOrEmpty(coaches_gender),
                    coaches_phone.getText(),
                    selectedOrEmpty(coaches_status),
                    textOrEmpty(file_path)
            );
            DialogHelper.showInfo("Successfully Added");
            showCoachData();
            coaches_clear(event);
        } catch (Exception e) {
            LOGGER.error("Failed to save coach {}", coachid, e);
            DialogHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void coaches_update(ActionEvent event) {
        String coachid = coaches_coachID.getText();
        String coachName = coaches_name.getText();
        String address = coaches_address.getText();
        String selectedGender = selectedOrEmpty(coaches_gender);
        String phone = coaches_phone.getText();
        String selectedStatus = selectedOrEmpty(coaches_status);
        String picture = textOrEmpty(file_path);

        if (DialogHelper.confirm("Are you sure you want to update Coach ID : '" + coachid + "'")) {
            try {
                coachService.updateCoach(coachid, coachName, address, selectedGender, phone, selectedStatus, picture);
                DialogHelper.showInfo("Successfully updated");
                showCoachData();
            } catch (Exception e) {
                LOGGER.error("Failed to update coach {}", coachid, e);
                DialogHelper.showError(e.getMessage());
            }
        } else {
            DialogHelper.showInfo("Update cancelled");
        }
    }

    @FXML
    private void coaches_delete(ActionEvent event) {
        String coachid = coaches_coachID.getText();
        if (coachid == null || coachid.trim().isEmpty()) {
            DialogHelper.showError("Please select a coach to delete.");
            return;
        }

        if (DialogHelper.confirm("Are you sure you want to delete Coach ID : '" + coachid + "'")) {
            try {
                executeCommand(coachService.deleteCoachCommand(coachid));
                DialogHelper.showInfo("Successfully Deleted");
                showCoachData();
                coaches_clear(event);
            } catch (Exception e) {
                LOGGER.error("Failed to delete coach {}", coachid, e);
                DialogHelper.showError(e.getMessage());
            }
        } else {
            DialogHelper.showInfo("Delete cancelled");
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
        file_path.setText("");
        coach_image_view.setImage(null);
    }

    @FXML
    public void coachesSelect() {
        Coach coach = selectedModel(coaches_table, CoachRow::coach);
        if (coach == null) {
            return;
        }
        coaches_coachID.setText(coach.coachId());
        coaches_name.setText(coach.name());
        coaches_address.setText(coach.address());
        coaches_phone.setText(coach.phone());
        coaches_gender.setValue(coach.gender());
        coaches_status.setValue(coach.status());
        loadPreviewImage(coach.picture(), coach_image_view, true);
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

    public void memberGenderList() {
        members_gender.setItems(FXCollections.observableArrayList(GENDERS));
    }

    public void memberSchedule() {
        members_schedule.setItems(FXCollections.observableArrayList(
                Arrays.stream(Schedule.values()).map(Schedule::toDbValue).toList()));
    }

    public void memberStatus() {
        members_status.setItems(FXCollections.observableArrayList(
                Arrays.stream(MemberStatus.values()).map(MemberStatus::toDbValue).toList()));
    }

    public void showMemberData() {
        memberListData.setAll(memberService.findAll().stream().map(MemberRow::new).toList());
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
    }

    @FXML
    public void memberSelect() {
        Member member = selectedModel(members_table, MemberRow::member);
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

        memberPicture = member.picture() == null ? "" : member.picture();
        member_image_view.setImage(null);
        loadPreviewImage(memberPicture, member_image_view, false);
        members_gender.setValue(member.gender());
        members_status.setValue(member.status());
        members_schedule.setValue(member.schedule());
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
        String memberid = members_memberid.getText();
        try {
            Command command = memberService.addMemberCommand(
                    members_email.getText(),
                    memberid,
                    members_name.getText(),
                    members_address.getText(),
                    members_phone.getText(),
                    selectedOrEmpty(members_gender),
                    selectedOrEmpty(members_schedule),
                    members_startDate.getValue(),
                    members_endDate.getValue(),
                    selectedOrEmpty(members_status),
                    memberPicture
            );
            executeCommand(command);
            DialogHelper.showInfo("Successfully Added");
            showMemberData();
            members_clear(event);
        } catch (Exception e) {
            LOGGER.error("Failed to save member {}", memberid, e);
            DialogHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void members_update(ActionEvent event) {
        String memberid = members_memberid.getText();
        if (DialogHelper.confirm("Are you sure you want to update member ID : '" + memberid + "'")) {
            try {
                Command command = memberService.updateMemberCommand(
                        members_email.getText(),
                        memberid,
                        members_name.getText(),
                        members_address.getText(),
                        members_phone.getText(),
                        selectedOrEmpty(members_gender),
                        selectedOrEmpty(members_schedule),
                        members_startDate.getValue(),
                        members_endDate.getValue(),
                        selectedOrEmpty(members_status),
                        memberPicture
                );
                executeCommand(command);
                DialogHelper.showInfo("Successfully updated");
                showMemberData();
                memberListData.stream().map(MemberRow::member)
                        .filter(member -> member.memberId().equals(memberid))
                        .findFirst().ifPresent(this::rememberMemberDraft);
            } catch (Exception e) {
                LOGGER.error("Failed to update member {}", memberid, e);
                DialogHelper.showError(e.getMessage());
            }
        } else {
            revertMemberDraft();
            DialogHelper.showInfo("Update cancelled");
        }
    }

    @FXML
    private void members_delete(ActionEvent event) {
        String memberid = members_memberid.getText();
        if (memberid == null || memberid.trim().isEmpty()) {
            DialogHelper.showError("Please select a member to delete.");
            return;
        }

        if (DialogHelper.confirm("Are you sure you want to delete member ID : '" + memberid + "'")) {
            try {
                executeCommand(memberService.deleteMemberCommand(memberid));
                DialogHelper.showInfo("Successfully deleted");
                showMemberData();
                members_clear(event);
            } catch (Exception e) {
                LOGGER.error("Failed to delete member {}", memberid, e);
                DialogHelper.showError(e.getMessage());
            }
        } else {
            DialogHelper.showInfo("Delete cancelled");
        }
    }

    @FXML
    private void members_clear(ActionEvent event) {
        memberDraft.clear();
        revertMemberButton.setDisable(true);
        memberPicture = "";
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
        member_image_view.setImage(null);
    }

    private void executeCommand(Command command) {
        commandHistory.execute(command);
        undoButton.setDisable(false);
    }

    @FXML
    private void undoLastOperation() {
        if (!commandHistory.canUndo()) {
            return;
        }
        try {
            commandHistory.undo();
            undoButton.setDisable(!commandHistory.canUndo());
            showMemberData();
            showCoachData();
            showPaymentData();
            payment_memberid();
            refreshDashboard();
            DialogHelper.showInfo("Last operation undone.");
        } catch (Exception e) {
            LOGGER.error("Could not undo the last operation", e);
            DialogHelper.showError(e.getMessage());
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

    public void showPaymentData() {
        paymentDataList.setAll(memberService.findAll().stream().map(MemberRow::new).toList());
        payment_col_email.setCellValueFactory(cell -> cell.getValue().cellValue(Member::email));
        payment_col_memberid.setCellValueFactory(cell -> cell.getValue().cellValue(Member::memberId));
        payment_col_name.setCellValueFactory(cell -> cell.getValue().cellValue(Member::name));
        payment_col_startDate.setCellValueFactory(cell -> cell.getValue().cellValue(Member::startDate));
        payment_col_endDate.setCellValueFactory(cell -> cell.getValue().cellValue(Member::endDate));
        payment_col_status.setCellValueFactory(cell -> cell.getValue().cellValue(Member::status));
    }

    public void displayTotal() {
        String selectedName = selectedValue(payment_name);
        String selectedId = selectedValue(payment_memberid);

        if (selectedName != null && selectedId != null) {
            Double price = memberService.findPriceByNameAndMemberId(selectedName, selectedId);
            if (price != null) {
                baseTotalPrice = price;
            }
        }
    }

    public void paymentDisplayTotal() {
        displayTotal();
        totalPrice = billingService.calculateTotal(baseTotalPrice, getSelectedDiscountStrategy());
        payment_total.setText(String.valueOf(totalPrice));
        recalculateChange();
    }

    public void paymentClear() {
        payment_name.getSelectionModel().clearSelection();
        payment_memberid.getSelectionModel().clearSelection();
        if (payment_method != null) {
            payment_method.setValue(PaymentMethod.CASH);
        }
        if (payment_discount != null) {
            payment_discount.setValue(discountFactory.getStrategy(DiscountType.NONE));
        }
        payment_total.setText("$0.0");
        payment_amount.setText("");
        payment_change.setText("$0.0");
        baseTotalPrice = 0.0;
        totalPrice = 0.0;
        amount = 0.0;
        change = 0.0;
    }

    @FXML
    public void payment_memberid() {
        List<String> dueIds = memberService.findDueMemberIds();
        payment_memberid.setItems(FXCollections.observableArrayList(dueIds));
        payment_name();
    }

    @FXML
    public void payment_name() {
        String selectedId = selectedValue(payment_memberid);
        ObservableList<String> listData = FXCollections.observableArrayList();

        if (selectedId != null && !selectedId.isEmpty()) {
            String memberName = memberService.findNameByMemberId(selectedId);
            if (memberName != null) {
                listData.add(memberName);
            }
        }
        payment_name.setItems(listData);
        if (!listData.isEmpty()) {
            payment_name.getSelectionModel().selectFirst();
        }
        paymentDisplayTotal();
    }

    @FXML
    public void paymentMethodChanged(ActionEvent event) {
        paymentDisplayTotal();
    }

    @FXML
    public void paymentDiscountChanged(ActionEvent event) {
        paymentDisplayTotal();
    }

    @FXML
    public void payment_amount() {
        paymentDisplayTotal();
    }

    private void recalculateChange() {
        String entered = payment_amount.getText();
        if (entered == null || entered.trim().isEmpty()) {
            amount = 0.0;
            change = 0.0;
            payment_change.setText("$0.0");
            return;
        }
        try {
            amount = Double.parseDouble(entered.trim());
            if (amount >= totalPrice) {
                change = Math.round((amount - totalPrice) * 100.0) / 100.0;
                payment_change.setText(String.valueOf(change));
            } else {
                change = 0.0;
                payment_change.setText("$0.0");
            }
        } catch (NumberFormatException e) {
            LOGGER.debug("Invalid payment amount entered: {}", entered, e);
        }
    }

    @FXML
    private void payFull(ActionEvent event) {
        var memberSelection = payment_memberid.getSelectionModel();
        if (memberSelection.isEmpty()) {
            DialogHelper.showError("Please Select member");
            return;
        }

        paymentDisplayTotal();

        String memberid = memberSelection.getSelectedItem();
        String memberName = selectedValue(payment_name);
        PaymentMethod selectedMethod = getSelectedPaymentMethod();
        DiscountStrategy selectedDiscount = getSelectedDiscountStrategy();

        if (DialogHelper.confirm("Are you sure you want to process " + selectedMethod + " payment for member ID : '" + memberid + "'?")) {
            try {
                PaymentRequest request = new PaymentRequest(memberid, memberName, amount, baseTotalPrice, selectedMethod);
                Receipt receipt = billingService.processPayment(request, selectedDiscount);

                if (receipt.isSuccessful()) {
                    DialogHelper.showInfo(receipt.getMessage());
                    showPaymentData();
                    payment_memberid();
                    paymentClear();
                } else {
                    DialogHelper.showError(receipt.getMessage());
                }
            } catch (Exception e) {
                LOGGER.error("Payment processing failed for member {}", memberid, e);
                DialogHelper.showError(e.getMessage());
            }
        }
    }

    @FXML
    public void paymentSelect() {
        Member member = selectedModel(payment_table, MemberRow::member);
        if (member == null) {
            return;
        }

        loadPreviewImage(member.picture(), payment_image_view, false);
        payment_memberid.setValue(member.memberId());
        payment_name.setValue(member.name());
        Double price = member.priceAmount();
        if (price != null) {
            baseTotalPrice = price;
            paymentDisplayTotal();
        }
    }

    public void DC() {
        DC.setText(String.valueOf(coachService.countActiveCoaches()));
    }

    public void DM() {
        DM.setText(String.valueOf(memberService.countPaidMembers()));
    }

    public void DT() {
        DT.setText("$ " + memberService.sumPaidRevenue());
    }

    public void dahsboardChart() {
        dashboardChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        List<IncomeSummary> summaries = memberService.getIncomeByStartDate(10);
        for (IncomeSummary summary : summaries) {
            series.getData().add(new XYChart.Data<>(summary.date(), summary.total()));
        }
        dashboardChart.getData().add(series);
    }

    @FXML
    private void myProf(ActionEvent event) {
        sceneNavigator.navigateTo(Settings, "/gym3/view/MyProf.fxml", "My Profile");
    }

    @FXML
    private void changePass(ActionEvent event) {
        sceneNavigator.navigateTo(Settings, "/gym3/view/changePassword.fxml", "Change Password");
    }

    @FXML
    private void recoveryAccount(ActionEvent event) {
        sceneNavigator.navigateTo(Settings, "/gym3/view/recoveryAccount.fxml", "Recovery Account");
    }

    @FXML
    private void deleteAccount(ActionEvent event) {
        sceneNavigator.navigateTo(Settings, "/gym3/view/deleteAccount.fxml", "Delete Account");
    }

    @FXML
    private void InsertImageCoach(ActionEvent event) {
        String path = chooseImageFor(left_main, coach_image_view);
        if (path != null) {
            file_path.setText(path);
        }
    }

    @FXML
    private void InsertImageMember(ActionEvent event) {
        String path = chooseImageFor(left_main2, member_image_view);
        if (path != null) {
            memberPicture = path;
        }
    }

    private String chooseImageFor(AnchorPane ownerPane, ImageView targetImageView) {
        FileChooser fileChooser = new FileChooser();
        Stage stage = (Stage) ownerPane.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file == null) {
            return null;
        }
        targetImageView.setImage(new Image(file.toURI().toString()));
        return file.getAbsolutePath().replace("\\", "\\\\");
    }

    private void loadPreviewImage(String path, ImageView targetView, boolean updatePathLabel) {
        if (path != null && !path.isEmpty()) {
            try {
                targetView.setImage(new Image("file:" + path));
                if (updatePathLabel) {
                    file_path.setText(path);
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to load preview image: {}", path, e);
            }
        } else {
            targetView.setImage(null);
            if (updatePathLabel) {
                file_path.setText("");
            }
        }
    }

    private PaymentMethod getSelectedPaymentMethod() {
        if (payment_method != null && payment_method.getValue() != null) {
            return payment_method.getValue();
        }
        return PaymentMethod.CASH;
    }

    private DiscountStrategy getSelectedDiscountStrategy() {
        if (payment_discount != null && payment_discount.getValue() != null) {
            return payment_discount.getValue();
        }
        return discountFactory.getStrategy(DiscountType.NONE);
    }

    private static <Row, Model> Model selectedModel(TableView<Row> table, Function<Row, Model> model) {
        Row row = table.getSelectionModel().getSelectedItem();
        return row == null ? null : model.apply(row);
    }

    private static <T> T selectedValue(ComboBox<T> comboBox) {
        return comboBox.getSelectionModel().getSelectedItem();
    }

    private String selectedOrEmpty(ComboBox<String> comboBox) {
        String selected = selectedValue(comboBox);
        return selected != null ? selected : "";
    }

    private String textOrEmpty(Label label) {
        return label.getText() != null ? label.getText() : "";
    }
}
