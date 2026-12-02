package gym3.service;

import gym3.exception.ValidationException;

public class ReportService {

    private final JasperReportExporter exporter;

    public ReportService() {
        this.exporter = new JasperReportExporter();
    }

    public ReportService(JasperReportExporter exporter) {
        if (exporter == null) {
            throw new ValidationException("JasperReportExporter cannot be null");
        }
        this.exporter = exporter;
    }

    public void generateCoachListReport() {
        exporter.exportAndShow("/gym3/reports/coachList.jrxml", "SELECT * FROM coach");
    }

    public void generateMemberListReport() {
        exporter.exportAndShow("/gym3/reports/memberList.jrxml", "SELECT * FROM member");
    }

    public void generatePaymentReceipt(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            throw new ValidationException("Member ID cannot be null or blank");
        }
        exporter.exportAndShow("/gym3/reports/payment.jrxml", "SELECT * FROM member WHERE memberid = '" + memberId + "'");
    }
}
