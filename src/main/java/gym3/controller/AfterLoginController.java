package gym3.controller;

import gym3.model.coachData;
import gym3.model.data;
import gym3.model.memberData;
import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;
import gym3.repository.CoachRepository;
import gym3.repository.MemberRepository;
import gym3.repository.UserRepository;
import gym3.service.BillingService;
import gym3.service.EmailNotificationService;
import gym3.service.ReportService;
import gym3.validator.CoachValidator;
import gym3.validator.MemberValidator;
import gym3.validator.ValidationResult;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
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

public class AfterLoginController implements Initializable {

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

    public String[] gender = {"Male", "Female", "Others"};
    public String[] gender2 = {"Male", "Female", "Others"};
    private final String[] status = {"Active", "Inactive"};
    private final String[] schedule = {"8am - 10am", "10am - 12pm", "12pm - 2pm", "2pm - 4pm", "4pm - 6pm", "6pm - 8pm", "8pm - 10pm"};
    private final String[] status2 = {"Paid", "Due"};

    private final CoachRepository coachRepository = new CoachRepository();
    private final MemberRepository memberRepository = new MemberRepository();
    private final UserRepository userRepository = new UserRepository();
    private final CoachValidator coachValidator = new CoachValidator();
    private final MemberValidator memberValidator = new MemberValidator();
    private final EmailNotificationService emailNotificationService = new EmailNotificationService();
    private final ReportService reportService = new ReportService();
    private final BillingService billingService = new BillingService();

    private ObservableList<coachData> coachListData;
    private ObservableList<memberData> memberListData;
    private ObservableList<memberData> paymentDataList;

    private double totalPrice;
    private double amount;
    private double change;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        LocalTime time = LocalTime.now();
        int hour = time.getHour();

        if (hour >= 5 && hour < 12) {
            showTIme.setText("Good Morning");
        } else if (hour >= 12 && hour < 18) {
            showTIme.setText("Good Afternoon");
        } else if (hour >= 18 && hour < 24) {
            showTIme.setText("Good Evening");
        }

        DC();
        DM();
        DT();
        dahsboardChart();
        displayUserName();

        coachesGenderList();
        coachesStatusList();
        showCoachData();

        memberGenderList();
        memberStatus();
        memberSchedule();
        showMemberData();

        payment_memberid();
        payment_name();
        showPaymentData();

        dashboard.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        dashboard.setOnMouseEntered(e -> dashboard.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        dashboard.setOnMouseExited(e -> dashboard.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));

        coaches.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        coaches.setOnMouseEntered(e -> coaches.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        coaches.setOnMouseExited(e -> coaches.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));

        members.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        members.setOnMouseEntered(e -> members.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        members.setOnMouseExited(e -> members.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));

        payment.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        payment.setOnMouseEntered(e -> payment.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        payment.setOnMouseExited(e -> payment.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));

        Settings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;");
        Settings.setOnMouseEntered(e -> Settings.setStyle("-fx-background-color: white; -fx-text-fill: black;"));
        Settings.setOnMouseExited(e -> Settings.setStyle("-fx-background-color: #1c1c1c; -fx-text-fill: white;"));
    }

    @FXML
    private void doLogout(ActionEvent event) throws IOException {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setContentText("Are you sure you want to log out?");
        Optional<ButtonType> option = alert.showAndWait();

        if (option.isPresent() && option.get().equals(ButtonType.OK)) {
            Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/Login.fxml"));
            Stage stage = new Stage();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
            doLogout.getScene().getWindow().hide();
        } else {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setContentText("canclled");
            info.showAndWait();
        }
    }

    @FXML
    private void switch_form(ActionEvent event) {
        if (event.getSource() == dashboard) {
            dashboard_form.setVisible(true);
            coach_form.setVisible(false);
            member_form.setVisible(false);
            payment_form.setVisible(false);
            settings_form.setVisible(false);

            DC();
            DM();
            DT();
            dahsboardChart();
        } else if (event.getSource() == coaches) {
            dashboard_form.setVisible(false);
            coach_form.setVisible(true);
            member_form.setVisible(false);
            payment_form.setVisible(false);
            settings_form.setVisible(false);

            coachesGenderList();
            coachesStatusList();
            showCoachData();
            CoachSearch();
        } else if (event.getSource() == members) {
            dashboard_form.setVisible(false);
            coach_form.setVisible(false);
            member_form.setVisible(true);
            payment_form.setVisible(false);
            settings_form.setVisible(false);

            memberGenderList();
            memberStatus();
            memberSchedule();
            showMemberData();
            MemberSearch();
        } else if (event.getSource() == payment) {
            dashboard_form.setVisible(false);
            coach_form.setVisible(false);
            member_form.setVisible(false);
            payment_form.setVisible(true);
            settings_form.setVisible(false);

            payment_memberid();
            payment_name();
            showPaymentData();
            PaymentSearch();
        } else if (event.getSource() == Settings) {
            dashboard_form.setVisible(false);
            coach_form.setVisible(false);
            member_form.setVisible(false);
            payment_form.setVisible(false);
            settings_form.setVisible(true);

            String user = data.useremail;
            if (user != null && !user.trim().isEmpty()) {
                String username = userRepository.findUsernameByEmail(user);
                if (username != null) {
                    accountName.setText(username.toUpperCase());
                }
            }
        }
    }

    public void displayUserName() {
        String user = data.useremail;
        if (user != null && !user.trim().isEmpty()) {
            String username = userRepository.findUsernameByEmail(user);
            if (username != null) {
                name.setText(username.toUpperCase());
            }
        }
    }

    public void coachesGenderList() {
        ObservableList<String> listData = FXCollections.observableArrayList(gender);
        coaches_gender.setItems(listData);
    }

    public void coachesStatusList() {
        ObservableList<String> listData = FXCollections.observableArrayList(status);
        coaches_status.setItems(listData);
    }

    public ObservableList<coachData> coachDataList() {
        return FXCollections.observableArrayList(coachRepository.findAll());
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
        String coachName = coaches_name.getText();
        String address = coaches_address.getText();
        String selectedGender = coaches_gender.getSelectionModel().getSelectedItem() != null ? coaches_gender.getSelectionModel().getSelectedItem() : "";
        String phone = coaches_phone.getText();
        String selectedStatus = coaches_status.getSelectionModel().getSelectedItem() != null ? coaches_status.getSelectionModel().getSelectedItem() : "";
        String picture = file_path.getText() != null ? file_path.getText() : "";

        ValidationResult validation = coachValidator.validate(coachid, coachName, address, selectedGender, phone, selectedStatus);
        if (!validation.isValid()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(validation.getErrorMessage());
            alert.showAndWait();
            return;
        }

        try {
            coachData newCoach = new coachData(coachid, coachName, address, selectedGender, phone, selectedStatus, picture);
            coachRepository.save(newCoach);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Successfully Added");
            alert.showAndWait();
            showCoachData();
            coaches_clear(event);
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void coaches_update(ActionEvent event) {
        String coachid = coaches_coachID.getText();
        String coachName = coaches_name.getText();
        String address = coaches_address.getText();
        String selectedGender = coaches_gender.getSelectionModel().getSelectedItem() != null ? coaches_gender.getSelectionModel().getSelectedItem() : "";
        String phone = coaches_phone.getText();
        String selectedStatus = coaches_status.getSelectionModel().getSelectedItem() != null ? coaches_status.getSelectionModel().getSelectedItem() : "";
        String picture = file_path.getText() != null ? file_path.getText() : "";

        ValidationResult validation = coachValidator.validate(coachid, coachName, address, selectedGender, phone, selectedStatus);
        if (!validation.isValid()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(validation.getErrorMessage());
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setContentText("Are you sure you want to update Coach ID : '" + coachid + "'");
        Optional<ButtonType> option = confirm.showAndWait();

        if (option.isPresent() && option.get().equals(ButtonType.OK)) {
            try {
                coachData updatedCoach = new coachData(coachid, coachName, address, selectedGender, phone, selectedStatus, picture);
                coachRepository.update(updatedCoach);

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setContentText("Successfully updated");
                alert.showAndWait();
                showCoachData();
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("update Cenclled");
            alert.showAndWait();
        }
    }

    @FXML
    private void coaches_delete(ActionEvent event) {
        String coachid = coaches_coachID.getText();
        if (coachid == null || coachid.trim().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Please select a coach to delete.");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setContentText("Are you sure you want to delete Coach ID : '" + coachid + "'");
        Optional<ButtonType> option = confirm.showAndWait();

        if (option.isPresent() && option.get().equals(ButtonType.OK)) {
            try {
                coachRepository.deleteById(coachid);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setContentText("Successfully Deleted");
                alert.showAndWait();
                showCoachData();
                coaches_clear(event);
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Delete Cenclled");
            alert.showAndWait();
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

        if (cd.getPicture() != null && !cd.getPicture().isEmpty()) {
            try {
                Image image = new Image("file:" + cd.getPicture());
                coach_image_view.setImage(image);
                file_path.setText(cd.getPicture());
            } catch (Exception ignored) {
            }
        } else {
            coach_image_view.setImage(null);
            file_path.setText("");
        }
    }

    @FXML
    private void docoachesListDownload(ActionEvent event) {
        try {
            reportService.generateCoachListReport();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Failed to generate coach report: " + e.getMessage());
            alert.showAndWait();
        }
    }

    public void memberGenderList() {
        ObservableList<String> listData = FXCollections.observableArrayList(gender2);
        members_gender.setItems(listData);
    }

    public void memberSchedule() {
        ObservableList<String> listData = FXCollections.observableArrayList(schedule);
        members_schedule.setItems(listData);
    }

    public void memberStatus() {
        ObservableList<String> listData = FXCollections.observableArrayList(status2);
        members_status.setItems(listData);
    }

    private ObservableList<memberData> memberDataList() {
        return FXCollections.observableArrayList(memberRepository.findAll());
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

        if (md.getPicture() != null && !md.getPicture().isEmpty()) {
            try {
                Image image = new Image("file:" + md.getPicture());
                member_image_view.setImage(image);
                file_path.setText(md.getPicture());
            } catch (Exception ignored) {
            }
        } else {
            member_image_view.setImage(null);
            file_path.setText("");
        }

        members_gender.setValue(md.getGender());
        members_status.setValue(md.getStatus());
        members_schedule.setValue(md.getSchedule());
    }

    @FXML
    private void members_add(ActionEvent event) {
        String email = members_email.getText();
        String memberid = members_memberid.getText();
        String memberName = members_name.getText();
        String address = members_address.getText();
        String phone = members_phone.getText();
        String selectedGender = members_gender.getSelectionModel().getSelectedItem() != null ? members_gender.getSelectionModel().getSelectedItem() : "";
        String selectedSchedule = members_schedule.getSelectionModel().getSelectedItem() != null ? members_schedule.getSelectionModel().getSelectedItem() : "";
        LocalDate startDate = members_startDate.getValue();
        LocalDate endDate = members_endDate.getValue();
        String selectedStatus = members_status.getSelectionModel().getSelectedItem() != null ? members_status.getSelectionModel().getSelectedItem() : "";
        String picture = file_path.getText() != null ? file_path.getText() : "";

        ValidationResult validation = memberValidator.validate(email, memberid, memberName, address, phone, selectedGender, selectedSchedule, startDate, endDate, selectedStatus);
        if (!validation.isValid()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(validation.getErrorMessage());
            alert.showAndWait();
            return;
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate);
        double calculatedPrice = days * 50.0;

        try {
            memberData newMember = new memberData(
                    email, 0, memberid, memberName, address, phone, selectedGender,
                    selectedSchedule, startDate.toString(), endDate.toString(),
                    String.valueOf(calculatedPrice), selectedStatus, picture
            );
            memberRepository.save(newMember);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Successfully Added");
            alert.showAndWait();
            showMemberData();
            members_clear(event);
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void members_update(ActionEvent event) {
        String email = members_email.getText();
        String memberid = members_memberid.getText();
        String memberName = members_name.getText();
        String address = members_address.getText();
        String phone = members_phone.getText();
        String selectedGender = members_gender.getSelectionModel().getSelectedItem() != null ? members_gender.getSelectionModel().getSelectedItem() : "";
        String selectedSchedule = members_schedule.getSelectionModel().getSelectedItem() != null ? members_schedule.getSelectionModel().getSelectedItem() : "";
        LocalDate startDate = members_startDate.getValue();
        LocalDate endDate = members_endDate.getValue();
        String selectedStatus = members_status.getSelectionModel().getSelectedItem() != null ? members_status.getSelectionModel().getSelectedItem() : "";
        String picture = file_path.getText() != null ? file_path.getText() : "";

        ValidationResult validation = memberValidator.validate(email, memberid, memberName, address, phone, selectedGender, selectedSchedule, startDate, endDate, selectedStatus);
        if (!validation.isValid()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(validation.getErrorMessage());
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setContentText("Are you sure you want to update member ID : '" + memberid + "'");
        Optional<ButtonType> option = confirm.showAndWait();

        if (option.isPresent() && option.get().equals(ButtonType.OK)) {
            long days = ChronoUnit.DAYS.between(startDate, endDate);
            double calculatedPrice = days * 50.0;

            try {
                memberData updatedMember = new memberData(
                        email, 0, memberid, memberName, address, phone, selectedGender,
                        selectedSchedule, startDate.toString(), endDate.toString(),
                        String.valueOf(calculatedPrice), selectedStatus, picture
                );
                memberRepository.update(updatedMember);

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setContentText("Successfully updated");
                alert.showAndWait();
                showMemberData();
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("update Cenclled");
            alert.showAndWait();
        }
    }

    @FXML
    private void members_delete(ActionEvent event) {
        String memberid = members_memberid.getText();
        if (memberid == null || memberid.trim().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Please select a member to delete.");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setContentText("Are you sure you want to delete member ID : '" + memberid + "'");
        Optional<ButtonType> option = confirm.showAndWait();

        if (option.isPresent() && option.get().equals(ButtonType.OK)) {
            try {
                memberRepository.deleteByMemberId(memberid);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setContentText("Successfully deleted");
                alert.showAndWait();
                showMemberData();
                members_clear(event);
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Delete Cenclled");
            alert.showAndWait();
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
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Failed to generate member report: " + e.getMessage());
            alert.showAndWait();
        }
    }

    public ObservableList<memberData> paymentListData() {
        return FXCollections.observableArrayList(memberRepository.findAll());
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
            Double price = memberRepository.findPriceByNameAndMemberId(selectedName, selectedId);
            if (price != null) {
                totalPrice = price;
            }
        }
    }

    public void paymentDisplayTotal() {
        displayTotal();
        payment_total.setText(String.valueOf(totalPrice));
    }

    public void paymentClear() {
        payment_name.getSelectionModel().clearSelection();
        payment_memberid.getSelectionModel().clearSelection();
        payment_total.setText("$0.0");
        payment_amount.setText("$0.0");
        payment_change.setText("$0.0");
        totalPrice = 0.0;
    }

    @FXML
    public void payment_memberid() {
        List<String> dueIds = memberRepository.findMemberIdsByStatus("Due");
        ObservableList<String> listData = FXCollections.observableArrayList(dueIds);
        payment_memberid.setItems(listData);
        payment_name();
    }

    @FXML
    public void payment_name() {
        String selectedId = payment_memberid.getSelectionModel().getSelectedItem();
        ObservableList<String> listData = FXCollections.observableArrayList();

        if (selectedId != null && !selectedId.isEmpty()) {
            String memberName = memberRepository.findNameByMemberId(selectedId);
            if (memberName != null) {
                listData.add(memberName);
            }
        }
        payment_name.setItems(listData);
        paymentDisplayTotal();
    }

    @FXML
    public void payment_amount() {
        paymentDisplayTotal();
        try {
            amount = Double.parseDouble(payment_amount.getText());
            if (amount >= totalPrice) {
                change = amount - totalPrice;
                payment_change.setText(String.valueOf(change));
            }
        } catch (NumberFormatException ignored) {
        }
    }

    @FXML
    private void payFull(ActionEvent event) {
        if (payment_memberid.getSelectionModel().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Please Select member");
            alert.showAndWait();
            return;
        }

        String memberid = payment_memberid.getSelectionModel().getSelectedItem();
        String memberName = payment_name.getSelectionModel().getSelectedItem();

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setContentText("Are you sure you want to payment member ID : '" + memberid + "'");
        Optional<ButtonType> option = confirm.showAndWait();

        if (option.isPresent() && option.get().equals(ButtonType.OK)) {
            try {
                PaymentRequest request = new PaymentRequest(memberid, memberName, amount, totalPrice, PaymentMethod.CASH);
                Receipt receipt = billingService.processPayment(request);

                if (receipt.isSuccessful()) {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setContentText("Updated");
                    alert.showAndWait();

                    showPaymentData();
                    paymentClear();
                } else {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setContentText(receipt.getMessage());
                    alert.showAndWait();
                }
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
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

        if (md.getPicture() != null && !md.getPicture().isEmpty()) {
            try {
                Image image = new Image("file:" + md.getPicture());
                payment_image_view.setImage(image);
            } catch (Exception ignored) {
            }
        } else {
            payment_image_view.setImage(null);
        }

        payment_memberid.setValue(md.getMemberid());
        payment_name.setValue(md.getName());
        payment_total.setText(String.valueOf(md.getPrice()));
    }

    @FXML
    public void PaymentSearch() {
        FilteredList<memberData> filter = new FilteredList<>(memberListData, e -> true);
        payment_Search.textProperty().addListener((observable, oldValue, newValue) -> {
            filter.setPredicate(predicateMemberData -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String searchKey = newValue.toLowerCase();
                return (predicateMemberData.getEmail() != null && predicateMemberData.getEmail().toLowerCase().contains(searchKey))
                        || (predicateMemberData.getId() != null && String.valueOf(predicateMemberData.getId()).contains(searchKey))
                        || (predicateMemberData.getName() != null && predicateMemberData.getName().toLowerCase().contains(searchKey))
                        || (predicateMemberData.getStartDate() != null && predicateMemberData.getStartDate().toLowerCase().contains(searchKey))
                        || (predicateMemberData.getEndDate() != null && predicateMemberData.getEndDate().toLowerCase().contains(searchKey))
                        || (predicateMemberData.getStatus() != null && predicateMemberData.getStatus().toLowerCase().contains(searchKey));
            });
        });

        SortedList<memberData> sortList = new SortedList<>(filter);
        sortList.comparatorProperty().bind(payment_table.comparatorProperty());
        payment_table.setItems(sortList);
    }

    @FXML
    public void MemberSearch() {
        FilteredList<memberData> filter = new FilteredList<>(memberListData, e -> true);
        Gym_member_search.textProperty().addListener((observable, oldValue, newValue) -> {
            filter.setPredicate(predicateMemberData -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String searchKey = newValue.toLowerCase();
                return (predicateMemberData.getEmail() != null && predicateMemberData.getEmail().toLowerCase().contains(searchKey))
                        || (predicateMemberData.getId() != null && String.valueOf(predicateMemberData.getId()).contains(searchKey))
                        || (predicateMemberData.getName() != null && predicateMemberData.getName().toLowerCase().contains(searchKey))
                        || (predicateMemberData.getAddress() != null && predicateMemberData.getAddress().toLowerCase().contains(searchKey))
                        || (predicateMemberData.getPhone() != null && predicateMemberData.getPhone().toLowerCase().contains(searchKey))
                        || (predicateMemberData.getGender() != null && predicateMemberData.getGender().toLowerCase().contains(searchKey))
                        || (predicateMemberData.getSchedule() != null && predicateMemberData.getSchedule().toLowerCase().contains(searchKey))
                        || (predicateMemberData.getStartDate() != null && predicateMemberData.getStartDate().toLowerCase().contains(searchKey))
                        || (predicateMemberData.getEndDate() != null && predicateMemberData.getEndDate().toLowerCase().contains(searchKey))
                        || (predicateMemberData.getStatus() != null && predicateMemberData.getStatus().toLowerCase().contains(searchKey));
            });
        });

        SortedList<memberData> sortList = new SortedList<>(filter);
        sortList.comparatorProperty().bind(members_table.comparatorProperty());
        members_table.setItems(sortList);
    }

    @FXML
    public void CoachSearch() {
        FilteredList<coachData> filter = new FilteredList<>(coachListData, e -> true);
        Gym_Coaches_Search.textProperty().addListener((observable, oldValue, newValue) -> {
            filter.setPredicate(predicateCoachData -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String searchKey = newValue.toLowerCase();
                return (predicateCoachData.getCoachid() != null && predicateCoachData.getCoachid().toLowerCase().contains(searchKey))
                        || (predicateCoachData.getName() != null && predicateCoachData.getName().toLowerCase().contains(searchKey))
                        || (predicateCoachData.getAddress() != null && predicateCoachData.getAddress().toLowerCase().contains(searchKey))
                        || (predicateCoachData.getGender() != null && predicateCoachData.getGender().toLowerCase().contains(searchKey))
                        || (predicateCoachData.getPhone() != null && predicateCoachData.getPhone().toLowerCase().contains(searchKey))
                        || (predicateCoachData.getStatus() != null && predicateCoachData.getStatus().toLowerCase().contains(searchKey));
            });
        });

        SortedList<coachData> sortList = new SortedList<>(filter);
        sortList.comparatorProperty().bind(coaches_table.comparatorProperty());
        coaches_table.setItems(sortList);
    }

    public void DC() {
        int count = coachRepository.countActiveCoaches();
        DC.setText(String.valueOf(count));
    }

    public void DM() {
        int count = memberRepository.countPaidMembers();
        DM.setText(String.valueOf(count));
    }

    public void DT() {
        double total = memberRepository.sumPaidMemberPrices();
        DT.setText("$ " + total);
    }

    public void dahsboardChart() {
        dashboardChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        List<MemberRepository.IncomeSummary> summaries = memberRepository.findIncomeByStartDate(10);
        for (MemberRepository.IncomeSummary summary : summaries) {
            series.getData().add(new XYChart.Data<>(summary.getDate(), summary.getTotal()));
        }
        dashboardChart.getData().add(series);
    }

    @FXML
    private void myProf(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/MyProf.fxml"));
        Stage stage = new Stage();
        Scene scene = new Scene(root);
        stage.setTitle("My Profile");
        stage.setScene(scene);
        stage.show();
        Settings.getScene().getWindow().hide();
    }

    @FXML
    private void changePass(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/changePassword.fxml"));
        Stage stage = new Stage();
        Scene scene = new Scene(root);
        stage.setTitle("Change Password");
        stage.setScene(scene);
        stage.show();
        Settings.getScene().getWindow().hide();
    }

    @FXML
    private void recoveryAccount(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/recoveryAccount.fxml"));
        Stage stage = new Stage();
        Scene scene = new Scene(root);
        stage.setTitle("Recovery Account");
        stage.setScene(scene);
        stage.show();
        Settings.getScene().getWindow().hide();
    }

    @FXML
    private void deleteAccount(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/gym3/view/deleteAccount.fxml"));
        Stage stage = new Stage();
        Scene scene = new Scene(root);
        stage.setTitle("Delete Account");
        stage.setScene(scene);
        stage.show();
        Settings.getScene().getWindow().hide();
    }

    @FXML
    private void InsertImageCoach(ActionEvent event) {
        FileChooser open = new FileChooser();
        Stage stage = (Stage) left_main.getScene().getWindow();
        File file = open.showOpenDialog(stage);

        if (file != null) {
            String path = file.getAbsolutePath().replace("\\", "\\\\");
            file_path.setText(path);
            Image image = new Image(file.toURI().toString());
            coach_image_view.setImage(image);
        }
    }

    @FXML
    private void InsertImageMember(ActionEvent event) {
        FileChooser open = new FileChooser();
        Stage stage = (Stage) left_main2.getScene().getWindow();
        File file = open.showOpenDialog(stage);

        if (file != null) {
            String path = file.getAbsolutePath().replace("\\", "\\\\");
            file_path.setText(path);
            Image image = new Image(file.toURI().toString());
            member_image_view.setImage(image);
        }
    }
}
