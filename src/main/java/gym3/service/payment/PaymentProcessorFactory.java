package gym3.service.payment;

import gym3.adapter.ExternalPaymentGateway;
import gym3.adapter.PaymentGatewayAdapter;
import gym3.exception.ValidationException;
import gym3.model.payment.PaymentMethod;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public class PaymentProcessorFactory {

    private final Map<PaymentMethod, PaymentProcessor> processors = new EnumMap<>(PaymentMethod.class);

    public PaymentProcessorFactory() {
        registerProcessor(new CashPaymentProcessor());
        registerProcessor(new CardPaymentProcessor());
        registerProcessor(new PaymentGatewayAdapter(new ExternalPaymentGateway()));
    }

    public void registerProcessor(PaymentProcessor processor) {
        if (processor == null || processor.getSupportedMethod() == null) {
            throw new ValidationException("Payment processor and supported method cannot be null");
        }
        processors.put(processor.getSupportedMethod(), processor);
    }

    public PaymentProcessor getProcessor(PaymentMethod method) {
        if (method == null) {
            throw new ValidationException("Payment method cannot be null");
        }
        PaymentProcessor processor = processors.get(method);
        if (processor == null) {
            throw new ValidationException("No payment processor registered for method: " + method);
        }
        return processor;
    }

    public Set<PaymentMethod> getSupportedMethods() {
        return Collections.unmodifiableSet(processors.keySet());
    }
}
