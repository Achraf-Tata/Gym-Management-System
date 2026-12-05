package gym3.api.dto;

import gym3.model.payment.*;

import java.time.LocalDateTime;

public record ReceiptResponse(
        String transactionId,
        String memberId,
        String memberName,
        double amountPaid,
        double totalPrice,
        double change,
        PaymentMethod paymentMethod,
        boolean successful,
        String message,
        LocalDateTime timestamp) {

    public static ReceiptResponse from(Receipt receipt) {
        return new ReceiptResponse(
                receipt.getTransactionId(),
                receipt.getMemberId(),
                receipt.getMemberName(),
                receipt.getAmountPaid(),
                receipt.getTotalPrice(),
                receipt.getChange(),
                receipt.getPaymentMethod(),
                receipt.isSuccessful(),
                receipt.getMessage(),
                receipt.getTimestamp()
        );
    }
}
