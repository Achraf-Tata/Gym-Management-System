package gym3.api.controller;

import gym3.api.dto.*;
import gym3.model.payment.*;
import gym3.service.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentApiController {

    private final BillingService billingService;
    private final MemberService memberService;

    public PaymentApiController(BillingService billingService, MemberService memberService) {
        this.billingService = billingService;
        this.memberService = memberService;
    }

    @GetMapping("/due")
    public List<String> listDueMemberIds() {
        return memberService.findDueMemberIds();
    }

    @GetMapping("/calculate")
    public PaymentTotalResponse calculateTotal(
            @RequestParam("baseAmount") double baseAmount,
            @RequestParam(name = "discountType", defaultValue = "NONE") DiscountType discountType) {
        double finalTotal = billingService.calculateTotal(baseAmount, discountType);
        return new PaymentTotalResponse(baseAmount, discountType, finalTotal);
    }

    @PostMapping
    public ResponseEntity<ReceiptResponse> processPayment(@Valid @RequestBody PaymentProcessRequest request) {
        PaymentRequest paymentRequest = new PaymentRequest(
                request.memberId(),
                request.memberName(),
                request.amountPaid(),
                request.totalPrice(),
                request.paymentMethod()
        );
        DiscountType discount = request.discountType() != null ? request.discountType() : DiscountType.NONE;
        Receipt receipt = billingService.processPayment(paymentRequest, discount);
        return ResponseEntity.ok(ReceiptResponse.from(receipt));
    }
}
