package gym3.service.payment;

import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentProcessorTest {
    private final PaymentProcessorFactory processors = new PaymentProcessorFactory();

    @ParameterizedTest
    @CsvSource({"10, false, 0", "20, true, 5"})
    void recordsCashPaidAndChange(double amountPaid, boolean successful, double change) {
        var receipt = processors.getProcessor(PaymentMethod.CASH)
                .process(new PaymentRequest("M01", "Mina", amountPaid, 15, PaymentMethod.CASH));

        assertThat(receipt.isSuccessful()).isEqualTo(successful);
        assertThat(receipt.getAmountPaid()).isEqualTo(amountPaid);
        assertThat(receipt.getTotalPrice()).isEqualTo(15);
        assertThat(receipt.getChange()).isEqualTo(change);
        assertThat(receipt.getPaymentMethod()).isEqualTo(PaymentMethod.CASH);
        assertThat(receipt.getTimestamp()).isNotNull();
    }

    @ParameterizedTest
    @EnumSource(value = PaymentMethod.class, names = {"CARD", "ONLINE"})
    void rejectsInvalidElectronicPaymentTotals(PaymentMethod method) {
        PaymentProcessor processor = processors.getProcessor(method);
        String expectedMessage = method == PaymentMethod.CARD
                ? "Invalid payment amount for card processing."
                : "Invalid amount for online payment gateway.";
        double[] invalidTotals = {0, -1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};

        for (double total : invalidTotals) {
            var receipt = processor.process(new PaymentRequest("M01", "Mina", 0, total, method));

            assertThat(receipt.isSuccessful()).as("%s with total %s", method, total).isFalse();
            assertThat(receipt.getMessage()).isEqualTo(expectedMessage);
        }
    }

    @ParameterizedTest
    @EnumSource(value = PaymentMethod.class, names = {"CARD", "ONLINE"})
    void acceptsFinitePositiveTotals(PaymentMethod method) {
        var receipt = processors.getProcessor(method)
                .process(new PaymentRequest("M01", "Mina", 0, 125.5, method));

        assertThat(receipt.isSuccessful()).isTrue();
        assertThat(receipt.getAmountPaid()).isEqualTo(125.5);
    }
}
