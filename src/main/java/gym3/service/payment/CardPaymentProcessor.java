package gym3.service.payment;

import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;

import java.time.LocalDateTime;
import java.util.UUID;

public class CardPaymentProcessor implements PaymentProcessor {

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
                    PaymentMethod.CARD,
                    false,
                    "Invalid payment amount for card processing.",
                    LocalDateTime.now()
            );
        }

        return new Receipt(
                "CARD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                request.getMemberId(),
                request.getMemberName(),
                request.getTotalPrice(),
                request.getTotalPrice(),
                0.0,
                PaymentMethod.CARD,
                true,
                "Credit/Debit card transaction authorized successfully.",
                LocalDateTime.now()
        );
    }

    @Override
    public PaymentMethod getSupportedMethod() {
        return PaymentMethod.CARD;
    }
}
