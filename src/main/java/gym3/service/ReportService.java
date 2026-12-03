package gym3.service;

import gym3.exception.ValidationException;
import gym3.service.report.ReportFactory;
import gym3.service.report.ReportType;

public class ReportService {

    private final ReportFactory reportFactory;

    public ReportService() {
        this(new ReportFactory());
    }

    public ReportService(JasperReportExporter exporter) {
        this(new ReportFactory(exporter));
    }

    public ReportService(ReportFactory reportFactory) {
        if (reportFactory == null) {
            throw new ValidationException("ReportFactory cannot be null");
        }
        this.reportFactory = reportFactory;
    }

    public void generateCoachListReport() {
        reportFactory.create(ReportType.COACH_LIST).generate();
    }

    public void generateMemberListReport() {
        reportFactory.create(ReportType.MEMBER_LIST).generate();
    }

    public void generatePaymentReceipt(String memberId) {
        reportFactory.create(ReportType.PAYMENT_RECEIPT).generate(memberId);
    }
}
