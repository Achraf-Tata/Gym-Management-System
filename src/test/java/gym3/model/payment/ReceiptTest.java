package gym3.model.payment;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class ReceiptTest {
    @Test
    void requiresATransactionIdAndPaymentMethod() {
        assertThatNullPointerException().isThrownBy(() ->
                new Receipt(null, "M-1", "Taylor", 15, 15, 0, PaymentMethod.CASH, true, "", null))
                .withMessage("transactionId");
        assertThatNullPointerException().isThrownBy(() ->
                new Receipt("R-1", "M-1", "Taylor", 15, 15, 0, null, true, "", null))
                .withMessage("paymentMethod");
    }
}
