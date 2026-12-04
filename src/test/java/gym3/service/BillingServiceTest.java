package gym3.service;

import gym3.exception.ValidationException;
import gym3.model.payment.DiscountType;
import gym3.model.payment.PaymentMethod;
import gym3.model.payment.PaymentRequest;
import gym3.model.payment.Receipt;
import gym3.repository.MemberRepository;
import gym3.service.discount.DiscountStrategyFactory;
import gym3.service.discount.VIPDiscount;
import gym3.service.payment.PaymentProcessor;
import gym3.service.payment.PaymentProcessorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillingServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private EmailNotificationService emailNotificationService;

    @Mock
    private ReportService reportService;

    private BillingService billingService;

    @BeforeEach
    void setUp() {
        billingService = new BillingService(
                new PaymentProcessorFactory(),
                new DiscountStrategyFactory(),
                memberRepository,
                emailNotificationService,
                reportService
        );
    }

    @Test
    void calculatesTotalsForStrategiesAndTypes() {
        assertThat(billingService.calculateTotal(1000.0, DiscountType.STUDENT)).isEqualTo(900.0);
        assertThat(billingService.calculateTotal(1000.0, new VIPDiscount())).isEqualTo(800.0);
        assertThat(billingService.calculateTotal(500.0, (gym3.service.discount.DiscountStrategy) null)).isEqualTo(500.0);
        assertThatThrownBy(() -> billingService.calculateTotal(-10.0, DiscountType.NONE))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void settlesSuccessfulDiscountedPaymentAndTriggersSideEffects() {
        when(memberRepository.findEmailByMemberId("M-1")).thenReturn("amina@gym.com");

        PaymentRequest request = new PaymentRequest("M-1", "Amina", 950.0, 1000.0, PaymentMethod.CASH);
        Receipt receipt = billingService.processPayment(request, DiscountType.STUDENT);

        assertThat(receipt.isSuccessful()).isTrue();
        assertThat(receipt.getTotalPrice()).isEqualTo(900.0);
        assertThat(receipt.getChange()).isEqualTo(50.0);
        verify(memberRepository).updateStatus("M-1", "Paid");
        verify(emailNotificationService).sendPaymentConfirmation("amina@gym.com", "Amina");
        verify(reportService).generatePaymentReceipt("M-1");
    }

    @Test
    void skipsPersistenceEmailAndReportWhenPaymentFails() {
        PaymentRequest insufficientCash = new PaymentRequest("M-2", "Karim", 500.0, 1000.0, PaymentMethod.CASH);
        Receipt receipt = billingService.processPayment(insufficientCash);

        assertThat(receipt.isSuccessful()).isFalse();
        verify(memberRepository, never()).updateStatus(anyString(), anyString());
        verify(emailNotificationService, never()).sendPaymentConfirmation(anyString(), anyString());
        verify(reportService, never()).generatePaymentReceipt(anyString());
    }

    @Test
    void completesPaymentEvenIfReceiptGenerationThrows() {
        when(memberRepository.findEmailByMemberId("M-3")).thenReturn("");
        doThrow(new IllegalStateException("Jasper missing")).when(reportService).generatePaymentReceipt("M-3");

        PaymentRequest cardRequest = new PaymentRequest("M-3", "Omar", 0.0, 1000.0, PaymentMethod.CARD);
        Receipt receipt = billingService.processPayment(cardRequest, DiscountType.VIP);

        assertThat(receipt.isSuccessful()).isTrue();
        assertThat(receipt.getTotalPrice()).isEqualTo(800.0);
        verify(memberRepository).updateStatus("M-3", "Paid");
        verify(emailNotificationService, never()).sendPaymentConfirmation(anyString(), anyString());
    }

    @Test
    void rejectsNullRequestsProcessorsAndDependencies() {
        assertThatThrownBy(() -> billingService.processPayment((PaymentRequest) null))
                .isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> billingService.processPayment(
                new PaymentRequest("M-1", "Amina", 100.0, 100.0, PaymentMethod.CASH),
                (PaymentProcessor) null
        )).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> new BillingService(null, memberRepository, emailNotificationService, reportService))
                .isInstanceOf(ValidationException.class);
    }
}
