package gym3.service.report;

import gym3.exception.ValidationException;
import gym3.service.JasperReportExporter;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

public class ReportFactory {

    private final Map<ReportType, Function<JasperReportExporter, Report>> creators = new EnumMap<>(ReportType.class);
    private final JasperReportExporter defaultExporter;

    public ReportFactory() {
        this(new JasperReportExporter());
    }

    public ReportFactory(JasperReportExporter defaultExporter) {
        if (defaultExporter == null) {
            throw new ValidationException("JasperReportExporter cannot be null");
        }
        this.defaultExporter = defaultExporter;
        creators.put(ReportType.COACH_LIST, CoachListReport::new);
        creators.put(ReportType.MEMBER_LIST, MemberListReport::new);
        creators.put(ReportType.PAYMENT_RECEIPT, PaymentReport::new);
    }

    public Report create(ReportType type) {
        return create(type, defaultExporter);
    }

    public Report create(ReportType type, JasperReportExporter exporter) {
        if (type == null) {
            throw new ValidationException("Report type cannot be null");
        }
        if (exporter == null) {
            throw new ValidationException("JasperReportExporter cannot be null");
        }
        Function<JasperReportExporter, Report> creator = creators.get(type);
        if (creator == null) {
            throw new ValidationException("Unsupported report type: " + type);
        }
        return creator.apply(exporter);
    }
}
