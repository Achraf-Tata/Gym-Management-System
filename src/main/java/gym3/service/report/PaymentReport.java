package gym3.service.report;

import gym3.exception.ValidationException;
import gym3.service.JasperReportExporter;
import gym3.util.ValidationUtils;

public class PaymentReport implements Report {

    private final JasperReportExporter exporter;

    public PaymentReport(JasperReportExporter exporter) {
        if (exporter == null) {
            throw new ValidationException("JasperReportExporter cannot be null");
        }
        this.exporter = exporter;
    }

    @Override
    public void generate(String memberId) {
        String validMemberId = ValidationUtils.requireNonBlank(memberId, "Member ID");
        exporter.exportAndShow("/gym3/reports/payment.jrxml", "SELECT * FROM member WHERE memberid = '" + validMemberId + "'");
    }
}
