package gym3.service.report;

import gym3.exception.ValidationException;
import gym3.util.ValidationUtils;

import java.util.Map;

public class PaymentReport implements Report {

    private final JasperReportLoader loader;

    public PaymentReport(JasperReportLoader loader) {
        if (loader == null) {
            throw new ValidationException("JasperReportLoader cannot be null");
        }
        this.loader = loader;
    }

    @Override
    public ReportData load(String memberId) {
        String validMemberId = ValidationUtils.requireNonBlank(memberId, "Member ID");
        return loader.load("/gym3/reports/payment.jrxml", Map.of("memberId", validMemberId));
    }
}
