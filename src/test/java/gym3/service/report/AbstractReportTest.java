package gym3.service.report;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AbstractReportTest {

    @Test
    void executesTemplateStepsInOrderBeforeDelegatingToLoader() {
        List<String> steps = new ArrayList<>();
        ReportData expected = new ReportData(null);

        ReportLoader loader = (resourcePath, parameters) -> {
            steps.add("load:" + resourcePath + ":" + parameters);
            return expected;
        };

        AbstractReport customReport = new AbstractReport(loader) {
            @Override
            protected String validateParameter(String parameter) {
                steps.add("validate");
                return parameter == null ? "" : parameter.trim();
            }

            @Override
            protected String templatePath() {
                steps.add("template");
                return "/gym3/reports/custom.jrxml";
            }

            @Override
            protected Map<String, Object> buildParameters(String parameter) {
                steps.add("parameters");
                return Map.of("filter", parameter);
            }
        };

        ReportData actual = customReport.load("  active  ");

        assertThat(actual).isSameAs(expected);
        assertThat(steps).containsExactly(
                "validate",
                "template",
                "parameters",
                "load:/gym3/reports/custom.jrxml:{filter=active}"
        );
    }
}
