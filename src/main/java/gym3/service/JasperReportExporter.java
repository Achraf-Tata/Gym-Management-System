package gym3.service;

import gym3.config.DatabaseConnectionManager;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JRDesignQuery;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.sql.Connection;

public class JasperReportExporter {

    public void exportAndShow(String reportResourcePath, String customQuery) {
        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            JasperDesign design = loadReportDesign(reportResourcePath);

            if (customQuery != null && !customQuery.trim().isEmpty()) {
                JRDesignQuery query = new JRDesignQuery();
                query.setText(customQuery);
                design.setQuery(query);
            }

            JasperReport report = JasperCompileManager.compileReport(design);
            JasperPrint print = JasperFillManager.fillReport(report, null, con);
            JasperViewer.viewReport(print, false);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate report from: " + reportResourcePath, e);
        }
    }

    private JasperDesign loadReportDesign(String resourcePath) throws Exception {
        try (InputStream stream = getClass().getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new FileNotFoundException("Report resource not found: " + resourcePath);
            }
            return JRXmlLoader.load(stream);
        }
    }
}
