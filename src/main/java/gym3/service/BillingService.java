package gym3.service;

import gym3.config.ServiceFactory;
import gym3.exception.ValidationException;
import gym3.model.domain.MemberStatus;
import gym3.model.payment.DiscountType;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;
import gym3.repository.MemberRepository;
import gym3.service.discount.DiscountStrategy;
import gym3.service.discount.DiscountStrategyFactory;
import gym3.service.discount.NoDiscount;
import gym3.service.notification.NotificationChannel;
import gym3.service.notification.NotificationFactory;
import gym3.service.notification.NotificationSender;
import gym3.service.payment.PaymentProcessor;
import gym3.service.payment.PaymentProcessorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BillingService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BillingService.class);

    private final PaymentProcessorFactory processorFactory;
    private final DiscountStrategyFactory discountFactory;
    private final MemberRepository memberRepository;
    private final NotificationSender notificationSender;
    private final ReportService reportService;

    public BillingService() {
        this(new PaymentProcessorFactory(), new DiscountStrategyFactory(), ServiceFactory.repositories().memberRepository(),
                new NotificationFactory().create(NotificationChannel.EMAIL), new ReportService());
    }

    public BillingService(PaymentProcessorFactory processorFactory, MemberRepository memberRepository,
                          NotificationSender notificationSender, ReportService reportService) {
        this(processorFactory, new DiscountStrategyFactory(), memberRepository,
                notificationSender, reportService);
    }

    public BillingService(PaymentProcessorFactory processorFactory, DiscountStrategyFactory discountFactory,
                          MemberRepository memberRepository, NotificationSender notificationSender,
                          ReportService reportService) {
        if (processorFactory == null || discountFactory == null || memberRepository == null
                || notificationSender == null || reportService == null) {
            throw new ValidationException("BillingService dependencies cannot be null");
        }
        this.processorFactory = processorFactory;
        this.discountFactory = discountFactory;
        this.memberRepository = memberRepository;
        this.notificationSender = notificationSender;
        this.reportService = reportService;
    }

    public double calculateTotal(double baseAmount, DiscountType discountType) {
        return calculateTotal(baseAmount, discountFactory.getStrategy(discountType));
    }

    public double calculateTotal(double baseAmount, DiscountStrategy discountStrategy) {
        if (baseAmount < 0) {
            throw new ValidationException("Base amount cannot be negative");
        }
        DiscountStrategy strategy = discountStrategy != null ? discountStrategy : new NoDiscount();
        return Math.max(0.0, strategy.apply(baseAmount));
    }

    public Receipt processPayment(PaymentRequest request) {
        return processPayment(request, new NoDiscount());
    }

    public Receipt processPayment(PaymentRequest request, DiscountType discountType) {
        return processPayment(request, discountFactory.getStrategy(discountType));
    }

    public Receipt processPayment(PaymentRequest request, DiscountStrategy discountStrategy) {
        if (request == null) {
            throw new ValidationException("Payment request cannot be null");
        }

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
        if (request == null) {
            throw new ValidationException("Payment request cannot be null");
        }
        if (processor == null) {
            throw new ValidationException("Payment processor cannot be null.");
        }

        Receipt receipt = processor.process(request);

        if (receipt.isSuccessful()) {
            memberRepository.updateStatus(request.getMemberId(), MemberStatus.PAID.toDbValue());

            String email = memberRepository.findEmailByMemberId(request.getMemberId());
            if (email != null && !email.trim().isEmpty()) {
                String recipientName = request.getMemberName() != null ? request.getMemberName() : "";
                notificationSender.sendPaymentConfirmation(email, recipientName);
            }

            try {
                reportService.generatePaymentReceipt(request.getMemberId());
            } catch (Exception e) {
                LOGGER.warn("Payment succeeded, but receipt report generation failed for member {}", request.getMemberId(), e);
            }
        }

        return receipt;
    }
}
