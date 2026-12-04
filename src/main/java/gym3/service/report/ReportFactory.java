package gym3.service.report;

import gym3.exception.ValidationException;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

public class ReportFactory {

    private final Map<ReportType, Function<JasperReportLoader, Report>> creators = new EnumMap<>(ReportType.class);
    private final JasperReportLoader defaultLoader;

    public ReportFactory() {
        this(new JasperReportLoader());
    }

    public ReportFactory(JasperReportLoader defaultLoader) {
        if (defaultLoader == null) {
            throw new ValidationException("JasperReportLoader cannot be null");
        }
        this.defaultLoader = defaultLoader;
        creators.put(ReportType.COACH_LIST, CoachListReport::new);
        creators.put(ReportType.MEMBER_LIST, MemberListReport::new);
        creators.put(ReportType.PAYMENT_RECEIPT, PaymentReport::new);
    }

    public Report create(ReportType type) {
        return create(type, defaultLoader);
    }

    public Report create(ReportType type, JasperReportLoader loader) {
        if (type == null) {
            throw new ValidationException("Report type cannot be null");
        }
        if (loader == null) {
            throw new ValidationException("JasperReportLoader cannot be null");
        }
        Function<JasperReportLoader, Report> creator = creators.get(type);
        if (creator == null) {
            throw new ValidationException("Unsupported report type: " + type);
        }
        return creator.apply(loader);
    }
}
