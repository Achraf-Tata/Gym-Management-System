package gym3.service.report;

import gym3.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportFactoryTest {

    @Mock
    private JasperReportLoader loader;

    @Test
    void createsCoachMemberAndPaymentReportsAndLoadsExpectedTemplates() {
        ReportFactory factory = new ReportFactory(loader);
        ReportData expected = new ReportData(null);

        when(loader.load("/gym3/reports/coachList.jrxml", Map.of())).thenReturn(expected);
        when(loader.load("/gym3/reports/memberList.jrxml", Map.of())).thenReturn(expected);
        when(loader.load("/gym3/reports/payment.jrxml", Map.of("memberId", "M-77"))).thenReturn(expected);

        Report coachReport = factory.create(ReportType.COACH_LIST);
        Report memberReport = factory.create(ReportType.MEMBER_LIST);
        Report paymentReport = factory.create(ReportType.PAYMENT_RECEIPT);

        assertThat(coachReport).isInstanceOf(CoachListReport.class).isInstanceOf(AbstractReport.class);
        assertThat(memberReport).isInstanceOf(MemberListReport.class).isInstanceOf(AbstractReport.class);
        assertThat(paymentReport).isInstanceOf(PaymentReport.class).isInstanceOf(AbstractReport.class);

        assertThat(coachReport.load(null)).isSameAs(expected);
        assertThat(memberReport.load(null)).isSameAs(expected);
        assertThat(paymentReport.load("  M-77  ")).isSameAs(expected);

        verify(loader).load("/gym3/reports/coachList.jrxml", Map.of());
        verify(loader).load("/gym3/reports/memberList.jrxml", Map.of());
        verify(loader).load("/gym3/reports/payment.jrxml", Map.of("memberId", "M-77"));
    }

    @Test
    void rejectsNullReportTypeNullLoaderAndBlankMemberIdForPaymentReport() {
        ReportFactory factory = new ReportFactory(loader);

        assertThatThrownBy(() -> new ReportFactory(null)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> factory.create(null)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> factory.create(ReportType.COACH_LIST, null)).isInstanceOf(ValidationException.class);

        Report paymentReport = factory.create(ReportType.PAYMENT_RECEIPT);
        assertThatThrownBy(() -> paymentReport.load("  ")).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> paymentReport.load(null)).isInstanceOf(ValidationException.class);
    }
}
