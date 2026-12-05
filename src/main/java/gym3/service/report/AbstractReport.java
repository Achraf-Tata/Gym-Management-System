package gym3.service.report;

import gym3.exception.ValidationException;

import java.util.Map;

public abstract class AbstractReport implements Report {

    private final ReportLoader loader;

    protected AbstractReport(ReportLoader loader) {
        if (loader == null) {
            throw new ValidationException("ReportLoader cannot be null");
        }
        this.loader = loader;
    }

    @Override
    public final ReportData load(String parameter) {
        String normalizedParameter = validateParameter(parameter);
        String templatePath = templatePath();
        Map<String, Object> parameters = buildParameters(normalizedParameter);
        return loader.load(templatePath, parameters);
    }

    protected String validateParameter(String parameter) {
        return parameter;
    }

    protected abstract String templatePath();

    protected Map<String, Object> buildParameters(String parameter) {
        return Map.of();
    }
}
