package gym3.model.payment;

import java.time.LocalDateTime;
import java.util.Objects;

public final class Receipt {

    private final String transactionId;
    private final String memberId;
    private final String memberName;
    private final double amountPaid;
    private final double totalPrice;
    private final double change;
    private final PaymentMethod paymentMethod;
    private final boolean successful;
    private final String message;
    private final LocalDateTime timestamp;

    public Receipt(String transactionId, String memberId, String memberName, double amountPaid,
                   double totalPrice, double change, PaymentMethod paymentMethod,
                   boolean successful, String message, LocalDateTime timestamp) {
        this.transactionId = Objects.requireNonNull(transactionId, "transactionId");
        this.memberId = memberId;
        this.memberName = memberName;
        this.amountPaid = amountPaid;
        this.totalPrice = totalPrice;
        this.change = change;
        this.paymentMethod = Objects.requireNonNull(paymentMethod, "paymentMethod");
        this.successful = successful;
        this.message = message;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public double getChange() {
        return change;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
