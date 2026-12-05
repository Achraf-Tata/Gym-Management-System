package gym3.api.dto;

import gym3.model.payment.DiscountType;

public record PaymentTotalResponse(double baseAmount, DiscountType discountType, double finalTotal) {
}
