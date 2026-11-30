package gym3.service;

public class ReportService {

    private final JasperReportExporter exporter;

    public ReportService() {
        this.exporter = new JasperReportExporter();
    }

    public ReportService(JasperReportExporter exporter) {
        this.exporter = exporter;
    }

    public void generateCoachListReport() {
        exporter.exportAndShow("/gym3/reports/coachList.jrxml", "SELECT * FROM coach");
    }

    public void generateMemberListReport() {
        exporter.exportAndShow("/gym3/reports/memberList.jrxml", "SELECT * FROM member");
    }

    public void generatePaymentReceipt(String memberId) {
        exporter.exportAndShow("/gym3/reports/payment.jrxml", "SELECT * FROM member WHERE memberid = '" + memberId + "'");
    }
}
