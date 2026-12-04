package gym3.service.payment;

import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;
import gym3.validator.PositiveAmountRule;

import java.util.UUID;

public class OnlinePaymentProcessor implements PaymentProcessor {

    private static final PositiveAmountRule TOTAL_RULE =
            new PositiveAmountRule("Invalid amount for online payment gateway.");

    @Override
    public Receipt process(PaymentRequest request) {
        Receipt.Builder receipt = Receipt.builder()
                .memberId(request.getMemberId())
                .memberName(request.getMemberName())
                .totalPrice(request.getTotalPrice())
                .paymentMethod(PaymentMethod.ONLINE);

        var error = TOTAL_RULE.validate(request.getTotalPrice());
        if (error.isPresent()) {
            return receipt
                    .transactionId(UUID.randomUUID().toString().substring(0, 8))
                    .amountPaid(request.getAmountPaid())
                    .message(error.get())
                    .build();
        }

        return receipt
                .transactionId("NET-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .amountPaid(request.getTotalPrice())
                .successful(true)
                .message("Online transaction confirmed via gateway.")
                .build();
    }

    @Override
    public PaymentMethod getSupportedMethod() {
        return PaymentMethod.ONLINE;
    }
}
