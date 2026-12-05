package gym3.service.report;

import gym3.exception.ReportException;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;

import java.io.OutputStream;

public final class JasperPdfExporter implements ReportExporter {
    @Override
    public void export(ReportData data, OutputStream out) {
        try {
            JasperExportManager.exportReportToPdfStream(data.print(), out);
        } catch (JRException e) {
            throw new ReportException("Could not export report as PDF.", e);
        }
    }
}
