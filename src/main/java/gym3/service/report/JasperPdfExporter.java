package gym3.service.report;

import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JRException;

import java.io.OutputStream;

public final class JasperPdfExporter implements ReportExporter {
    @Override
    public void export(ReportData data, OutputStream out) throws JRException {
        JasperExportManager.exportReportToPdfStream(data.print(), out);
    }
}
