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

    private Receipt(Builder builder) {
        this.transactionId = Objects.requireNonNull(builder.transactionId, "transactionId");
        this.memberId = builder.memberId;
        this.memberName = builder.memberName;
        this.amountPaid = builder.amountPaid;
        this.totalPrice = builder.totalPrice;
        this.change = builder.change;
        this.paymentMethod = Objects.requireNonNull(builder.paymentMethod, "paymentMethod");
        this.successful = builder.successful;
        this.message = builder.message;
        this.timestamp = builder.timestamp != null ? builder.timestamp : LocalDateTime.now();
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

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String transactionId;
        private String memberId;
        private String memberName;
        private double amountPaid;
        private double totalPrice;
        private double change;
        private PaymentMethod paymentMethod;
        private boolean successful;
        private String message;
        private LocalDateTime timestamp;

        private Builder() {
        }

        public Builder transactionId(String transactionId) {
            this.transactionId = transactionId;
            return this;
        }

        public Builder memberId(String memberId) {
            this.memberId = memberId;
            return this;
        }

        public Builder memberName(String memberName) {
            this.memberName = memberName;
            return this;
        }

        public Builder amountPaid(double amountPaid) {
            this.amountPaid = amountPaid;
            return this;
        }

        public Builder totalPrice(double totalPrice) {
            this.totalPrice = totalPrice;
            return this;
        }

        public Builder change(double change) {
            this.change = change;
            return this;
        }

        public Builder paymentMethod(PaymentMethod paymentMethod) {
            this.paymentMethod = paymentMethod;
            return this;
        }

        public Builder successful(boolean successful) {
            this.successful = successful;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Receipt build() {
            return new Receipt(this);
        }
    }
}
