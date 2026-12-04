package gym3.service.report;

import net.sf.jasperreports.engine.JRException;

import java.io.OutputStream;

@FunctionalInterface
public interface ReportExporter {
    void export(ReportData data, OutputStream out) throws JRException;
}
