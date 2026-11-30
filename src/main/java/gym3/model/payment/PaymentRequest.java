package gym3.model.payment;

public class PaymentRequest {

    private final String memberId;
    private final String memberName;
    private final double amountPaid;
    private final double totalPrice;
    private final PaymentMethod paymentMethod;

    public PaymentRequest(String memberId, String memberName, double amountPaid, double totalPrice, PaymentMethod paymentMethod) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.amountPaid = amountPaid;
        this.totalPrice = totalPrice;
        this.paymentMethod = paymentMethod != null ? paymentMethod : PaymentMethod.CASH;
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

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
}
