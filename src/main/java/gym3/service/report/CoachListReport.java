package gym3.service.report;

import gym3.exception.ValidationException;
import gym3.service.JasperReportExporter;

public class CoachListReport implements Report {

    private final JasperReportExporter exporter;

    public CoachListReport(JasperReportExporter exporter) {
        if (exporter == null) {
            throw new ValidationException("JasperReportExporter cannot be null");
        }
        this.exporter = exporter;
    }

    @Override
    public void generate(String parameter) {
        exporter.exportAndShow("/gym3/reports/coachList.jrxml", "SELECT * FROM coach");
    }
}
