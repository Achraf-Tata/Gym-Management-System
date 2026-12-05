package gym3.service.report;

import gym3.exception.ReportException;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleHtmlExporterOutput;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class HtmlReportExporter implements ReportExporter {
    @Override
    public void export(ReportData data, OutputStream out) {
        try {
            var exporter = new HtmlExporter();
            exporter.setExporterInput(new SimpleExporterInput(data.print()));
            exporter.setExporterOutput(new SimpleHtmlExporterOutput(out, StandardCharsets.UTF_8.name()));
            exporter.exportReport();
        } catch (JRException e) {
            throw new ReportException("Failed to export report as HTML", e);
        }
    }
}
