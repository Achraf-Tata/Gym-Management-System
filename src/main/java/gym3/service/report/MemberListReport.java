package gym3.service.report;

public class MemberListReport extends AbstractReport {

    public MemberListReport(ReportLoader loader) {
        super(loader);
    }

    @Override
    protected String templatePath() {
        return "/gym3/reports/memberList.jrxml";
    }
}
