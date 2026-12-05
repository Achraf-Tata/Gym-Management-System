package gym3.service.report;

import gym3.exception.ReportException;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.export.JRCsvMetadataExporter;
import net.sf.jasperreports.export.SimpleCsvMetadataExporterConfiguration;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleWriterExporterOutput;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class CsvReportExporter implements ReportExporter {
    @Override
    public void export(ReportData data, OutputStream out) {
        try {
            var exporter = new JRCsvMetadataExporter();
            var configuration = new SimpleCsvMetadataExporterConfiguration();
            configuration.setEscapeFormula(true);
            configuration.setWriteBOM(true);
            exporter.setConfiguration(configuration);
            exporter.setExporterInput(new SimpleExporterInput(data.print()));
            exporter.setExporterOutput(new SimpleWriterExporterOutput(out, StandardCharsets.UTF_8.name()));
            exporter.exportReport();
        } catch (JRException e) {
            throw new ReportException("Could not export report as CSV.", e);
        }
    }
}
