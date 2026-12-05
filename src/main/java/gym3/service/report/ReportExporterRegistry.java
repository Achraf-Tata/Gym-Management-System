package gym3.service.report;

import gym3.exception.ValidationException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ReportExporterRegistry {
    private final Map<String, ReportExporter> exporters = new LinkedHashMap<>();

    public ReportExporterRegistry() {
        register("pdf", new JasperPdfExporter());
        register("csv", new CsvReportExporter());
        register("xlsx", new ExcelReportExporter());
        register("html", new HtmlReportExporter());
    }

    public void register(String extension, ReportExporter exporter) {
        if (exporter == null) {
            throw new ValidationException("Report exporter is required.");
        }
        exporters.put(normalize(extension), exporter);
    }

    public ReportExporter get(String extension) {
        ReportExporter exporter = exporters.get(normalize(extension));
        if (exporter == null) {
            throw new ValidationException("Unsupported export format: " + extension);
        }
        return exporter;
    }

    public List<String> formats() {
        return List.copyOf(exporters.keySet());
    }

    private String normalize(String extension) {
        if (extension == null || !extension.matches("[a-zA-Z0-9]+")) {
            throw new ValidationException("An export file extension is required.");
        }
        return extension.toLowerCase(Locale.ROOT);
    }
}
