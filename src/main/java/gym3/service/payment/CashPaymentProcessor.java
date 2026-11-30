package gym3.service.payment;

import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;

import java.time.LocalDateTime;
import java.util.UUID;

public class CashPaymentProcessor implements PaymentProcessor {

    @Override
    public Receipt process(PaymentRequest request) {
        if (request.getAmountPaid() < request.getTotalPrice()) {
            return new Receipt(
                    UUID.randomUUID().toString().substring(0, 8),
                    request.getMemberId(),
                    request.getMemberName(),
                    request.getAmountPaid(),
                    request.getTotalPrice(),
                    0.0,
                    PaymentMethod.CASH,
                    false,
                    "Insufficient cash provided.",
                    LocalDateTime.now()
            );
        }

        double change = request.getAmountPaid() - request.getTotalPrice();
        return new Receipt(
                UUID.randomUUID().toString().substring(0, 8),
                request.getMemberId(),
                request.getMemberName(),
                request.getAmountPaid(),
                request.getTotalPrice(),
                change,
                PaymentMethod.CASH,
                true,
                "Cash payment processed successfully.",
                LocalDateTime.now()
        );
    }

    @Override
    public PaymentMethod getSupportedMethod() {
        return PaymentMethod.CASH;
    }
}
