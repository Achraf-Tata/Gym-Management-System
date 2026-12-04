package gym3.service.report;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;

import java.io.OutputStream;

public final class ExcelReportExporter implements ReportExporter {
    @Override
    public void export(ReportData data, OutputStream out) throws JRException {
        var exporter = new JRXlsxExporter();
        var configuration = new SimpleXlsxReportConfiguration();
        configuration.setRemoveEmptySpaceBetweenRows(true);
        configuration.setRemoveEmptySpaceBetweenColumns(true);
        configuration.setDetectCellType(true);
        exporter.setConfiguration(configuration);
        exporter.setExporterInput(new SimpleExporterInput(data.print()));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
        exporter.exportReport();
    }
}
