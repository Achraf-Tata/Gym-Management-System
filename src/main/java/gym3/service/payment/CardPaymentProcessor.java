package gym3.service.payment;

import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;
import gym3.validator.PositiveAmountRule;

import java.util.UUID;

public class CardPaymentProcessor implements PaymentProcessor {

    private static final PositiveAmountRule TOTAL_RULE =
            new PositiveAmountRule("Invalid payment amount for card processing.");

    @Override
    public Receipt process(PaymentRequest request) {
        Receipt.Builder receipt = Receipt.builder()
                .memberId(request.getMemberId())
                .memberName(request.getMemberName())
                .totalPrice(request.getTotalPrice())
                .paymentMethod(PaymentMethod.CARD);

        var error = TOTAL_RULE.validate(request.getTotalPrice());
        if (error.isPresent()) {
            return receipt
                    .transactionId(UUID.randomUUID().toString().substring(0, 8))
                    .amountPaid(request.getAmountPaid())
                    .message(error.get())
                    .build();
        }

        return receipt
                .transactionId("CARD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .amountPaid(request.getTotalPrice())
                .successful(true)
                .message("Credit/Debit card transaction authorized successfully.")
                .build();
    }

    @Override
    public PaymentMethod getSupportedMethod() {
        return PaymentMethod.CARD;
    }
}
