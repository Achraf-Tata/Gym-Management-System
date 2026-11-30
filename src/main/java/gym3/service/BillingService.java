package gym3.service;

import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;
import gym3.repository.MemberRepository;
import gym3.service.discount.DiscountStrategy;
import gym3.service.discount.NoDiscount;
import gym3.service.payment.PaymentProcessor;
import gym3.service.payment.PaymentProcessorFactory;

public class BillingService {

    private final PaymentProcessorFactory processorFactory;
    private final MemberRepository memberRepository;
    private final EmailNotificationService emailNotificationService;
    private final ReportService reportService;

    public BillingService() {
        this(new PaymentProcessorFactory(), new MemberRepository(), new EmailNotificationService(), new ReportService());
    }

    public BillingService(PaymentProcessorFactory processorFactory, MemberRepository memberRepository,
                          EmailNotificationService emailNotificationService, ReportService reportService) {
        this.processorFactory = processorFactory;
        this.memberRepository = memberRepository;
        this.emailNotificationService = emailNotificationService;
        this.reportService = reportService;
    }

    public double calculateTotal(double baseAmount, DiscountStrategy discountStrategy) {
        if (discountStrategy == null) {
            discountStrategy = new NoDiscount();
        }
        return Math.max(0.0, discountStrategy.apply(baseAmount));
    }

    public Receipt processPayment(PaymentRequest request) {
        return processPayment(request, new NoDiscount());
    }

    public Receipt processPayment(PaymentRequest request, DiscountStrategy discountStrategy) {
        double finalPrice = calculateTotal(request.getTotalPrice(), discountStrategy);
        PaymentRequest adjustedRequest = new PaymentRequest(
                request.getMemberId(),
                request.getMemberName(),
                request.getAmountPaid(),
                finalPrice,
                request.getPaymentMethod()
        );

        PaymentProcessor processor = processorFactory.getProcessor(adjustedRequest.getPaymentMethod());
        return processPayment(adjustedRequest, processor);
    }

    public Receipt processPayment(PaymentRequest request, PaymentProcessor processor) {
        if (processor == null) {
            throw new IllegalArgumentException("Payment processor cannot be null.");
        }

        Receipt receipt = processor.process(request);

        if (receipt.isSuccessful()) {
            memberRepository.updateStatus(request.getMemberId(), "Paid");

            String email = memberRepository.findEmailByMemberId(request.getMemberId());
            if (email != null && !email.trim().isEmpty()) {
                String recipientName = request.getMemberName() != null ? request.getMemberName() : "";
                emailNotificationService.sendPaymentConfirmation(email, recipientName);
            }

            try {
                reportService.generatePaymentReceipt(request.getMemberId());
            } catch (Exception ignored) {
            }
        }

        return receipt;
    }
}
