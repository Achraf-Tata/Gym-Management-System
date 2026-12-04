package gym3.service;

import gym3.exception.ValidationException;
import gym3.service.report.ReportData;
import gym3.service.report.ReportExporterRegistry;
import gym3.service.report.ReportFactory;
import gym3.service.report.ReportType;
import gym3.util.ReportPreview;
import net.sf.jasperreports.engine.JRException;

import java.io.OutputStream;

public class ReportService {

    private final ReportFactory reportFactory;
    private final ReportExporterRegistry exporters;

    public ReportService() {
        this(new ReportFactory());
    }

    public ReportService(ReportFactory reportFactory) {
        this(reportFactory, new ReportExporterRegistry());
    }

    public ReportService(ReportFactory reportFactory, ReportExporterRegistry exporters) {
        if (reportFactory == null) {
            throw new ValidationException("ReportFactory cannot be null");
        }
        if (exporters == null) {
            throw new ValidationException("Report exporter registry is required.");
        }
        this.reportFactory = reportFactory;
        this.exporters = exporters;
    }

    public void generateCoachListReport() {
        preview(ReportType.COACH_LIST, null);
    }

    public void generateMemberListReport() {
        preview(ReportType.MEMBER_LIST, null);
    }

    public void generatePaymentReceipt(String memberId) {
        preview(ReportType.PAYMENT_RECEIPT, memberId);
    }

    public ReportData prepare(ReportType type, String parameter) {
        return reportFactory.create(type).load(parameter);
    }

    public void export(ReportData data, String extension, OutputStream out) throws JRException {
        exporters.get(extension).export(data, out);
    }

    private void preview(ReportType type, String parameter) {
        ReportData report = prepare(type, parameter);
        ReportPreview.show(report, exporters.formats(), (extension, out) -> export(report, extension, out));
    }
}
