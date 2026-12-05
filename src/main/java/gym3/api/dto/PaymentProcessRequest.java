package gym3.api.dto;

import gym3.model.payment.*;
import jakarta.validation.constraints.*;

public record PaymentProcessRequest(
        @NotBlank String memberId,
        @NotBlank String memberName,
        @PositiveOrZero double amountPaid,
        @PositiveOrZero double totalPrice,
        @NotNull PaymentMethod paymentMethod,
        DiscountType discountType) {
}
