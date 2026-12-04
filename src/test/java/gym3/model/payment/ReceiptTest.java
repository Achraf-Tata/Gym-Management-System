package gym3.model.payment;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class ReceiptTest {
    @Test
    void requiresATransactionIdAndPaymentMethod() {
        assertThatNullPointerException().isThrownBy(() -> Receipt.builder().paymentMethod(PaymentMethod.CASH).build())
                .withMessage("transactionId");
        assertThatNullPointerException().isThrownBy(() -> Receipt.builder().transactionId("R-1").build())
                .withMessage("paymentMethod");
    }

    @Test
    void buildsIndependentReceiptsWithTheSpecifiedValues() {
        LocalDateTime timestamp = LocalDateTime.of(2026, 12, 4, 12, 0);
        Receipt.Builder builder = Receipt.builder()
                .transactionId("R-1")
                .memberId("M-1")
                .memberName("Taylor")
                .totalPrice(15)
                .paymentMethod(PaymentMethod.CASH)
                .timestamp(timestamp);

        Receipt declined = builder.amountPaid(10).message("Insufficient cash").build();
        Receipt accepted = builder.amountPaid(20).change(5).successful(true).message("Paid").build();

        assertThat(declined.isSuccessful()).isFalse();
        assertThat(declined.getAmountPaid()).isEqualTo(10);
        assertThat(declined.getChange()).isZero();
        assertThat(declined.getMessage()).isEqualTo("Insufficient cash");
        assertThat(accepted.isSuccessful()).isTrue();
        assertThat(accepted.getAmountPaid()).isEqualTo(20);
        assertThat(accepted.getTotalPrice()).isEqualTo(15);
        assertThat(accepted.getChange()).isEqualTo(5);
        assertThat(accepted.getTimestamp()).isEqualTo(timestamp);
    }
}
