package gym3.service.report;

import gym3.exception.ValidationException;

import java.util.Map;

public class MemberListReport implements Report {

    private final JasperReportLoader loader;

    public MemberListReport(JasperReportLoader loader) {
        if (loader == null) {
            throw new ValidationException("JasperReportLoader cannot be null");
        }
        this.loader = loader;
    }

    @Override
    public ReportData load(String parameter) {
        return loader.load("/gym3/reports/memberList.jrxml", Map.of());
    }
}
