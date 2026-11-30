package gym3.service.payment;

import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;

public interface PaymentProcessor {

    Receipt process(PaymentRequest request);

    PaymentMethod getSupportedMethod();
}
