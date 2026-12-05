package gym3.service.report;

import java.io.OutputStream;

@FunctionalInterface
public interface ReportExporter {
    void export(ReportData data, OutputStream out);
}
