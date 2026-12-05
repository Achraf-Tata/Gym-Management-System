package gym3.service.report;

import gym3.util.ValidationUtils;

import java.util.Map;

public class PaymentReport extends AbstractReport {

    public PaymentReport(ReportLoader loader) {
        super(loader);
    }

    @Override
    protected String validateParameter(String memberId) {
        return ValidationUtils.requireNonBlank(memberId, "Member ID");
    }

    @Override
    protected String templatePath() {
        return "/gym3/reports/payment.jrxml";
    }

    @Override
    protected Map<String, Object> buildParameters(String memberId) {
        return Map.of("memberId", memberId);
    }
}
