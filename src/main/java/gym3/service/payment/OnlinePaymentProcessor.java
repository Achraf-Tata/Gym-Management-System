package gym3.service.payment;

import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;

import java.time.LocalDateTime;
import java.util.UUID;

public class OnlinePaymentProcessor implements PaymentProcessor {

    @Override
    public Receipt process(PaymentRequest request) {
        if (request.getTotalPrice() <= 0) {
            return new Receipt(
                    UUID.randomUUID().toString().substring(0, 8),
                    request.getMemberId(),
                    request.getMemberName(),
                    request.getAmountPaid(),
                    request.getTotalPrice(),
                    0.0,
                    PaymentMethod.ONLINE,
                    false,
                    "Invalid amount for online payment gateway.",
                    LocalDateTime.now()
            );
        }

        return new Receipt(
                "NET-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                request.getMemberId(),
                request.getMemberName(),
                request.getTotalPrice(),
                request.getTotalPrice(),
                0.0,
                PaymentMethod.ONLINE,
                true,
                "Online transaction confirmed via gateway.",
                LocalDateTime.now()
        );
    }

    @Override
    public PaymentMethod getSupportedMethod() {
        return PaymentMethod.ONLINE;
    }
}
