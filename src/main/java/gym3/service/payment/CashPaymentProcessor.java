package gym3.service.payment;

import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;

import java.util.UUID;

public class CashPaymentProcessor implements PaymentProcessor {

    @Override
    public Receipt process(PaymentRequest request) {
        Receipt.Builder receipt = Receipt.builder()
                .transactionId(UUID.randomUUID().toString().substring(0, 8))
                .memberId(request.getMemberId())
                .memberName(request.getMemberName())
                .amountPaid(request.getAmountPaid())
                .totalPrice(request.getTotalPrice())
                .paymentMethod(PaymentMethod.CASH);

        if (request.getAmountPaid() < request.getTotalPrice()) {
            return receipt
                    .message("Insufficient cash provided.")
                    .build();
        }

        double change = request.getAmountPaid() - request.getTotalPrice();
        return receipt
                .change(change)
                .successful(true)
                .message("Cash payment processed successfully.")
                .build();
    }

    @Override
    public PaymentMethod getSupportedMethod() {
        return PaymentMethod.CASH;
    }
}
