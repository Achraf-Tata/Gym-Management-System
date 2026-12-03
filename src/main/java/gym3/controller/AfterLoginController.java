package gym3.controller;

import gym3.model.IncomeSummary;
import gym3.model.UserProfile;
import gym3.model.coachData;
import gym3.model.data;
import gym3.model.memberData;
import gym3.model.payment.DiscountType;
import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;
import gym3.service.BillingService;
import gym3.service.CoachService;
import gym3.service.MemberService;
import gym3.service.ReportService;
import gym3.service.UserProfileService;
import gym3.service.discount.DiscountStrategy;
import gym3.service.discount.DiscountStrategyFactory;
import gym3.service.payment.PaymentProcessorFactory;
import gym3.util.DialogHelper;
import gym3.util.SceneNavigator;
import gym3.util.TableSearchHelper;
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
import javafx.scene.control.cell.PropertyValueFactory;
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
import java.util.List;
import java.util.ResourceBundle;

public class AfterLoginController implements Initializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(AfterLoginController.class);

    @FXML
    private Button doLogout;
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
    private TableView<coachData> coaches_table;
    @FXML
    private TableColumn<coachData, String> coaches_col_coachID;
    @FXML
    private TableColumn<coachData, String> coaches_col_name;
    @FXML
    private TableColumn<coachData, String> coaches_col_address;
    @FXML
    private TableColumn<coachData, String> coaches_col_gender;
    @FXML
    private TableColumn<coachData, String> coaches_col_phone;
    @FXML
    private TableColumn<coachData, String> coaches_col_status;
    @FXML
    private TableView<memberData> members_table;
    @FXML
    private TableColumn<memberData, String> member_col_email;
    @FXML
    private TableColumn<memberData, String> member_col_memberid;
    @FXML
    private TableColumn<memberData, String> member_col_name;
    @FXML
    private TableColumn<memberData, String> member_col_address;
    @FXML
    private TableColumn<memberData, String> member_col_phone;
    @FXML
    private TableColumn<memberData, String> member_col_gender;
    @FXML
    private TableColumn<memberData, String> member_col_schedule;
    @FXML
    private TableColumn<memberData, String> member_col_startDate;
    @FXML
    private TableColumn<memberData, String> member_col_endDate;
    @FXML
    private TableColumn<memberData, String> member_col_price;
    @FXML
    private TableColumn<memberData, String> member_col_status;
    @FXML
    private Button members_update;
    @FXML
    private Button members_delete;
    @FXML
    private Button members_clear;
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
    private TableView<memberData> payment_table;
    @FXML
    private TableColumn<memberData, String> payment_col_email;
    @FXML
    private TableColumn<memberData, String> payment_col_memberid;
    @FXML
    private TableColumn<memberData, String> payment_col_name;
    @FXML
    private TableColumn<memberData, String> payment_col_startDate;
    @FXML
    private TableColumn<memberData, String> payment_col_endDate;
    @FXML
    private TableColumn<memberData, String> payment_col_status;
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

    private final String[] gender = { "Male", "Female", "Others" };
    private final String[] coachStatuses = { "Active", "Inactive" };
    private final String[] schedules = { "8am - 10am", "10am - 12pm", "12pm - 2pm", "2pm - 4pm", "4pm - 6pm",
            "6pm - 8pm", "8pm - 10pm" };
    private final String[] memberStatuses = { "Paid", "Due" };

    private final CoachService coachService = new CoachService();
    private final MemberService memberService = new MemberService();
    private final UserProfileService userProfileService = new UserProfileService();
    private final SceneNavigator sceneNavigator = new SceneNavigator();
    private final ReportService reportService = new ReportService();
    private final PaymentProcessorFactory processorFactory = new PaymentProcessorFactory();
    private final DiscountStrategyFactory discountFactory = new DiscountStrategyFactory();
    private final BillingService billingService = new BillingService();

    private ObservableList<coachData> coachListData;
    private ObservableList<memberData> memberListData;
    private ObservableList<memberData> paymentDataList;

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
            CoachSearch();
        } else if (source == members) {
            memberGenderList();
            memberStatus();
            memberSchedule();
            showMemberData();
            MemberSearch();
        } else if (source == payment) {
            payment_memberid();
            payment_name();
            showPaymentData();
            PaymentSearch();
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
                .map(UserProfile::username)
                .map(String::toUpperCase)
                .ifPresent(targetLabel::setText);
    }

    public void coachesGenderList() {
        coaches_gender.setItems(FXCollections.observableArrayList(gender));
    }

    public void coachesStatusList() {
        coaches_status.setItems(FXCollections.observableArrayList(coachStatuses));
    }

    public ObservableList<coachData> coachDataList() {
        return FXCollections.observableArrayList(coachService.findAll());
    }

    public void showCoachData() {
        coachListData = coachDataList();
        coaches_col_coachID.setCellValueFactory(new PropertyValueFactory<>("coachid"));
        coaches_col_name.setCellValueFactory(new PropertyValueFactory<>("name"));
        coaches_col_address.setCellValueFactory(new PropertyValueFactory<>("address"));
        coaches_col_gender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        coaches_col_phone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        coaches_col_status.setCellValueFactory(new PropertyValueFactory<>("status"));
        coaches_table.setItems(coachListData);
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
                coachService.deleteCoach(coachid);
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
        coachData cd = coaches_table.getSelectionModel().getSelectedItem();
        int num = coaches_table.getSelectionModel().getSelectedIndex();
        if (num < 0 || cd == null) {
            return;
        }
        coaches_coachID.setText(cd.getCoachid());
        coaches_name.setText(cd.getName());
        coaches_address.setText(cd.getAddress());
        coaches_phone.setText(cd.getPhone());
        coaches_gender.setValue(cd.getGender());
        coaches_status.setValue(cd.getStatus());
        loadPreviewImage(cd.getPicture(), coach_image_view, true);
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
        members_gender.setItems(FXCollections.observableArrayList(gender));
    }

    public void memberSchedule() {
        members_schedule.setItems(FXCollections.observableArrayList(schedules));
    }

    public void memberStatus() {
        members_status.setItems(FXCollections.observableArrayList(memberStatuses));
    }

    private ObservableList<memberData> memberDataList() {
        return FXCollections.observableArrayList(memberService.findAll());
    }

    public void showMemberData() {
        memberListData = memberDataList();
        member_col_email.setCellValueFactory(new PropertyValueFactory<>("email"));
        member_col_memberid.setCellValueFactory(new PropertyValueFactory<>("memberid"));
        member_col_name.setCellValueFactory(new PropertyValueFactory<>("name"));
        member_col_address.setCellValueFactory(new PropertyValueFactory<>("address"));
        member_col_phone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        member_col_gender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        member_col_schedule.setCellValueFactory(new PropertyValueFactory<>("schedule"));
        member_col_startDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        member_col_endDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        member_col_price.setCellValueFactory(new PropertyValueFactory<>("price"));
        member_col_status.setCellValueFactory(new PropertyValueFactory<>("status"));
        members_table.setItems(memberListData);
    }

    @FXML
    public void memberSelect() {
        memberData md = members_table.getSelectionModel().getSelectedItem();
        int num = members_table.getSelectionModel().getSelectedIndex();
        if (num < 0 || md == null) {
            return;
        }

        members_email.setText(md.getEmail());
        members_memberid.setText(md.getMemberid());
        members_name.setText(md.getName());
        members_address.setText(md.getAddress());
        members_phone.setText(md.getPhone());

        if (md.getStartDate() != null && !md.getStartDate().isEmpty()) {
            members_startDate.setValue(LocalDate.parse(md.getStartDate()));
        }
        if (md.getEndDate() != null && !md.getEndDate().isEmpty()) {
            members_endDate.setValue(LocalDate.parse(md.getEndDate()));
        }

        loadPreviewImage(md.getPicture(), member_image_view, true);
        members_gender.setValue(md.getGender());
        members_status.setValue(md.getStatus());
        members_schedule.setValue(md.getSchedule());
    }

    @FXML
    private void members_add(ActionEvent event) {
        String memberid = members_memberid.getText();
        try {
            memberService.addMember(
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
                    textOrEmpty(file_path)
            );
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
                memberService.updateMember(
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
                        textOrEmpty(file_path)
                );
                DialogHelper.showInfo("Successfully updated");
                showMemberData();
            } catch (Exception e) {
                LOGGER.error("Failed to update member {}", memberid, e);
                DialogHelper.showError(e.getMessage());
            }
        } else {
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
                memberService.deleteMember(memberid);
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
        file_path.setText("");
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

    public ObservableList<memberData> paymentListData() {
        return FXCollections.observableArrayList(memberService.findAll());
    }

    public void showPaymentData() {
        paymentDataList = paymentListData();
        payment_col_email.setCellValueFactory(new PropertyValueFactory<>("email"));
        payment_col_memberid.setCellValueFactory(new PropertyValueFactory<>("memberid"));
        payment_col_name.setCellValueFactory(new PropertyValueFactory<>("name"));
        payment_col_startDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        payment_col_endDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        payment_col_status.setCellValueFactory(new PropertyValueFactory<>("status"));
        payment_table.setItems(paymentDataList);
    }

    public void displayTotal() {
        String selectedName = payment_name.getSelectionModel().getSelectedItem();
        String selectedId = payment_memberid.getSelectionModel().getSelectedItem();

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
        String selectedId = payment_memberid.getSelectionModel().getSelectedItem();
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
        if (payment_memberid.getSelectionModel().isEmpty()) {
            DialogHelper.showError("Please Select member");
            return;
        }

        paymentDisplayTotal();

        String memberid = payment_memberid.getSelectionModel().getSelectedItem();
        String memberName = payment_name.getSelectionModel().getSelectedItem();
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
        memberData md = payment_table.getSelectionModel().getSelectedItem();
        int num = payment_table.getSelectionModel().getSelectedIndex();
        if (num < 0 || md == null) {
            return;
        }

        loadPreviewImage(md.getPicture(), payment_image_view, false);
        payment_memberid.setValue(md.getMemberid());
        payment_name.setValue(md.getName());
        if (md.getPrice() != null && !md.getPrice().isBlank()) {
            try {
                baseTotalPrice = Double.parseDouble(md.getPrice());
                paymentDisplayTotal();
            } catch (NumberFormatException e) {
                LOGGER.debug("Invalid stored price for member {}: {}", md.getMemberid(), md.getPrice(), e);
            }
        }
    }

    @FXML
    public void PaymentSearch() {
        ObservableList<memberData> source = paymentDataList != null ? paymentDataList : memberListData;
        TableSearchHelper.bindSearch(payment_Search, source, payment_table, (member, key) -> containsAny(
                key,
                member.getEmail(),
                member.getId() != null ? String.valueOf(member.getId()) : null,
                member.getName(),
                member.getStartDate(),
                member.getEndDate(),
                member.getStatus()
        ));
    }

    @FXML
    public void MemberSearch() {
        TableSearchHelper.bindSearch(Gym_member_search, memberListData, members_table, (member, key) -> containsAny(
                key,
                member.getEmail(),
                member.getId() != null ? String.valueOf(member.getId()) : null,
                member.getName(),
                member.getAddress(),
                member.getPhone(),
                member.getGender(),
                member.getSchedule(),
                member.getStartDate(),
                member.getEndDate(),
                member.getStatus()
        ));
    }

    @FXML
    public void CoachSearch() {
        TableSearchHelper.bindSearch(Gym_Coaches_Search, coachListData, coaches_table, (coach, key) -> containsAny(
                key,
                coach.getCoachid(),
                coach.getName(),
                coach.getAddress(),
                coach.getGender(),
                coach.getPhone(),
                coach.getStatus()
        ));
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
        chooseImageFor(left_main, coach_image_view);
    }

    @FXML
    private void InsertImageMember(ActionEvent event) {
        chooseImageFor(left_main2, member_image_view);
    }

    private void chooseImageFor(AnchorPane ownerPane, ImageView targetImageView) {
        FileChooser fileChooser = new FileChooser();
        Stage stage = (Stage) ownerPane.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            String path = file.getAbsolutePath().replace("\\", "\\\\");
            file_path.setText(path);
            targetImageView.setImage(new Image(file.toURI().toString()));
        }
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

    private String selectedOrEmpty(ComboBox<String> comboBox) {
        String selected = comboBox.getSelectionModel().getSelectedItem();
        return selected != null ? selected : "";
    }

    private String textOrEmpty(Label label) {
        return label.getText() != null ? label.getText() : "";
    }

    private boolean containsAny(String key, String... values) {
        for (String value : values) {
            if (value != null && value.toLowerCase().contains(key)) {
                return true;
            }
        }
        return false;
    }
}
