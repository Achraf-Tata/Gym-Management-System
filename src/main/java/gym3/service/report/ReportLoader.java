package gym3.service.report;

import java.util.Map;

public interface ReportLoader {
    ReportData load(String resourcePath, Map<String, Object> parameters);
}
