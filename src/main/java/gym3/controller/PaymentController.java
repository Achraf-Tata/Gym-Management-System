package gym3.controller;

import gym3.exception.ValidationException;
import gym3.model.domain.Member;
import gym3.model.payment.*;
import gym3.service.*;
import gym3.service.discount.*;
import gym3.service.payment.PaymentProcessorFactory;
import gym3.util.*;
import gym3.viewmodel.MemberRow;
import javafx.collections.*;
import javafx.event.ActionEvent;
import javafx.fxml.*;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.util.StringConverter;
import org.slf4j.*;

import java.net.URL;
import java.util.*;

public class PaymentController implements Initializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentController.class);

    @FXML
    private TextField payment_Search;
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
    private ImageView payment_image_view;

    private final MemberService memberService;
    private final BillingService billingService;
    private final PaymentProcessorFactory processorFactory;
    private final DiscountStrategyFactory discountFactory;
    private final ObservableList<MemberRow> paymentDataList = FXCollections.observableArrayList();

    private double baseTotalPrice;
    private double totalPrice;
    private double amount;

    public PaymentController(MemberService memberService,
                             BillingService billingService,
                             PaymentProcessorFactory processorFactory,
                             DiscountStrategyFactory discountFactory) {
        if (memberService == null || billingService == null || processorFactory == null || discountFactory == null) {
            throw new ValidationException("PaymentController dependencies cannot be null");
        }
        this.memberService = memberService;
        this.billingService = billingService;
        this.processorFactory = processorFactory;
        this.discountFactory = discountFactory;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        payment_col_email.setCellValueFactory(cell -> cell.getValue().cellValue(Member::email));
        payment_col_memberid.setCellValueFactory(cell -> cell.getValue().cellValue(Member::memberId));
        payment_col_name.setCellValueFactory(cell -> cell.getValue().cellValue(Member::name));
        payment_col_startDate.setCellValueFactory(cell -> cell.getValue().cellValue(Member::startDate));
        payment_col_endDate.setCellValueFactory(cell -> cell.getValue().cellValue(Member::endDate));
        payment_col_status.setCellValueFactory(cell -> cell.getValue().cellValue(Member::status));
        ControllerUiSupport.applyStatusPillFactory(payment_col_status);

        initializeSelectors();
        TableSearchHelper.bindSearch(payment_Search, paymentDataList, payment_table,
                (row, query) -> memberService.matchesPaymentSearch(row.member(), query));
    }

    public void refresh() {
        paymentDataList.setAll(memberService.findAll().stream().map(MemberRow::new).toList());
        updateDueMemberIds();
        payment_name();
    }

    private void initializeSelectors() {
        payment_method.setItems(FXCollections.observableArrayList(processorFactory.getSupportedMethods()));
        payment_method.setValue(PaymentMethod.CASH);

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

    @FXML
    public void payment_memberid() {
        updateDueMemberIds();
        payment_name();
    }

    private void updateDueMemberIds() {
        List<String> dueIds = paymentDataList.stream()
                .map(MemberRow::member)
                .filter(member -> "Due".equalsIgnoreCase(member.status()))
                .map(Member::memberId)
                .toList();
        payment_memberid.setItems(FXCollections.observableArrayList(dueIds));
    }

    @FXML
    public void payment_name() {
        String selectedId = ControllerUiSupport.selectedValue(payment_memberid);
        ObservableList<String> names = FXCollections.observableArrayList();
        baseTotalPrice = 0.0;
        if (selectedId != null && !selectedId.isEmpty()) {
            paymentDataList.stream()
                    .map(MemberRow::member)
                    .filter(member -> selectedId.equals(member.memberId()))
                    .findFirst()
                    .ifPresent(member -> {
                        if (member.name() != null) {
                            names.add(member.name());
                        }
                        Double price = member.priceAmount();
                        if (price != null) {
                            baseTotalPrice = price;
                        }
                    });
        }
        payment_name.setItems(names);
        if (!names.isEmpty()) {
            payment_name.getSelectionModel().selectFirst();
        }
        updateTotals();
    }

    @FXML
    public void paymentMethodChanged(ActionEvent event) {
        updateTotals();
    }

    @FXML
    public void paymentDiscountChanged(ActionEvent event) {
        updateTotals();
    }

    @FXML
    public void payment_amount() {
        updateTotals();
    }

    @FXML
    public void paymentSelect() {
        Member member = ControllerUiSupport.selectedModel(payment_table, MemberRow::member);
        if (member == null) {
            return;
        }
        ControllerUiSupport.loadPreviewImage(member.picture(), payment_image_view);
        payment_memberid.setValue(member.memberId());
        payment_name.setValue(member.name());
        Double price = member.priceAmount();
        if (price != null) {
            baseTotalPrice = price;
            updateTotals();
        }
    }

    @FXML
    private void payFull(ActionEvent event) {
        var memberSelection = payment_memberid.getSelectionModel();
        if (memberSelection.isEmpty()) {
            DialogHelper.showError("Please Select member");
            return;
        }
        updateTotals();

        String memberId = memberSelection.getSelectedItem();
        String memberName = ControllerUiSupport.selectedValue(payment_name);
        PaymentMethod selectedMethod = payment_method.getValue() != null ? payment_method.getValue() : PaymentMethod.CASH;
        DiscountStrategy selectedDiscount = selectedDiscount();

        if (!DialogHelper.confirm("Are you sure you want to process " + selectedMethod + " payment for member ID : '" + memberId + "'?")) {
            return;
        }
        try {
            PaymentRequest request = new PaymentRequest(memberId, memberName, amount, baseTotalPrice, selectedMethod);
            Receipt receipt = billingService.processPayment(request, selectedDiscount);
            if (receipt.isSuccessful()) {
                DialogHelper.showInfo(receipt.getMessage());
                refresh();
                clearSelection();
            } else {
                DialogHelper.showError(receipt.getMessage());
            }
        } catch (Exception e) {
            LOGGER.error("Payment processing failed for member {}", memberId, e);
            DialogHelper.showError(e.getMessage());
        }
    }

    private void updateTotals() {
        totalPrice = billingService.calculateTotal(baseTotalPrice, selectedDiscount());
        payment_total.setText(String.format(Locale.US, "$%.2f", totalPrice));
        recalculateChange();
    }

    private void recalculateChange() {
        String entered = payment_amount.getText();
        if (entered == null || entered.trim().isEmpty()) {
            amount = 0.0;
            payment_change.setText("$0.00");
            return;
        }
        try {
            amount = Double.parseDouble(entered.trim());
            double change = amount >= totalPrice ? Math.round((amount - totalPrice) * 100.0) / 100.0 : 0.0;
            payment_change.setText(String.format(Locale.US, "$%.2f", change));
        } catch (NumberFormatException e) {
            LOGGER.debug("Invalid payment amount entered: {}", entered, e);
        }
    }

    private void clearSelection() {
        payment_name.getSelectionModel().clearSelection();
        payment_memberid.getSelectionModel().clearSelection();
        payment_method.setValue(PaymentMethod.CASH);
        payment_discount.setValue(discountFactory.getStrategy(DiscountType.NONE));
        payment_total.setText("$0.00");
        payment_amount.setText("");
        payment_change.setText("$0.00");
        baseTotalPrice = 0.0;
        totalPrice = 0.0;
        amount = 0.0;
    }

    private DiscountStrategy selectedDiscount() {
        return payment_discount.getValue() != null
                ? payment_discount.getValue()
                : discountFactory.getStrategy(DiscountType.NONE);
    }
}
