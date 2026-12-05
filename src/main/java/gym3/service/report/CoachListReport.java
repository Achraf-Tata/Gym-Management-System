package gym3.service.report;

public class CoachListReport extends AbstractReport {

    public CoachListReport(ReportLoader loader) {
        super(loader);
    }

    @Override
    protected String templatePath() {
        return "/gym3/reports/coachList.jrxml";
    }
}
