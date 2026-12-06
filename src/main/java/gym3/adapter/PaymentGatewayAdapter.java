package gym3.adapter;

import gym3.exception.ValidationException;
import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;
import gym3.service.payment.PaymentProcessor;

public class PaymentGatewayAdapter implements PaymentProcessor {

    private final ExternalPaymentGateway gateway;

    public PaymentGatewayAdapter(ExternalPaymentGateway gateway) {
        if (gateway == null) {
            throw new ValidationException("ExternalPaymentGateway cannot be null");
        }
        this.gateway = gateway;
    }

    @Override
    public Receipt process(PaymentRequest request) {
        if (request == null) {
            throw new ValidationException("Payment request cannot be null");
        }
        double total = request.getTotalPrice();
        if (!Double.isFinite(total) || total <= 0) {
            return Receipt.builder()
                    .transactionId("GW-ERR")
                    .memberId(request.getMemberId())
                    .memberName(request.getMemberName())
                    .amountPaid(0.0)
                    .totalPrice(total)
                    .change(0.0)
                    .paymentMethod(PaymentMethod.ONLINE)
                    .successful(false)
                    .message("Invalid amount for online payment gateway.")
                    .build();
        }

        long amountCents = Math.round(total * 100.0);
        ExternalPaymentGateway.ChargeResult result = gateway.chargeInCents(request.getMemberId(), amountCents);

        return Receipt.builder()
                .transactionId(result.referenceId())
                .memberId(request.getMemberId())
                .memberName(request.getMemberName())
                .amountPaid(result.approved() ? total : 0.0)
                .totalPrice(total)
                .change(0.0)
                .paymentMethod(PaymentMethod.ONLINE)
                .successful(result.approved())
                .message(result.approved()
                        ? "Online payment processed successfully."
                        : "Online payment declined by gateway.")
                .build();
    }

    @Override
    public PaymentMethod getSupportedMethod() {
        return PaymentMethod.ONLINE;
    }
}
