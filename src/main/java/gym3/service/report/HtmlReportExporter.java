package gym3.service.report;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleHtmlExporterOutput;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class HtmlReportExporter implements ReportExporter {
    @Override
    public void export(ReportData data, OutputStream out) throws JRException {
        var exporter = new HtmlExporter();
        exporter.setExporterInput(new SimpleExporterInput(data.print()));
        exporter.setExporterOutput(new SimpleHtmlExporterOutput(out, StandardCharsets.UTF_8.name()));
        exporter.exportReport();
    }
}
