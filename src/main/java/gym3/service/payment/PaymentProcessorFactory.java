package gym3.service.payment;

import gym3.model.payment.PaymentMethod;

import java.util.EnumMap;
import java.util.Map;

public class PaymentProcessorFactory {

    private final Map<PaymentMethod, PaymentProcessor> processors = new EnumMap<>(PaymentMethod.class);

    public PaymentProcessorFactory() {
        registerProcessor(new CashPaymentProcessor());
        registerProcessor(new CardPaymentProcessor());
        registerProcessor(new OnlinePaymentProcessor());
    }

    public void registerProcessor(PaymentProcessor processor) {
        if (processor != null && processor.getSupportedMethod() != null) {
            processors.put(processor.getSupportedMethod(), processor);
        }
    }

    public PaymentProcessor getProcessor(PaymentMethod method) {
        PaymentProcessor processor = processors.get(method);
        if (processor == null) {
            throw new IllegalArgumentException("No payment processor registered for method: " + method);
        }
        return processor;
    }
}
