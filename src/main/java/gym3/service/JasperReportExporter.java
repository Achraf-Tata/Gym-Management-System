package gym3.service;

import gym3.config.DatabaseConnectionManager;
import gym3.exception.DatabaseException;
import gym3.exception.ValidationException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JRDesignQuery;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.sql.Connection;

public class JasperReportExporter {

    private static final Logger LOGGER = LoggerFactory.getLogger(JasperReportExporter.class);

    public void exportAndShow(String reportResourcePath, String customQuery) {
        if (reportResourcePath == null || reportResourcePath.isBlank()) {
            throw new ValidationException("Report resource path cannot be null or blank");
        }

        try (Connection con = DatabaseConnectionManager.getInstance().getConnection()) {
            JasperDesign design = loadReportDesign(reportResourcePath);

            if (customQuery != null && !customQuery.trim().isEmpty()) {
                JRDesignQuery query = new JRDesignQuery();
                query.setText(customQuery);
                design.setQuery(query);
            }

            JasperReport report = JasperCompileManager.compileReport(design);
            JasperPrint print = JasperFillManager.fillReport(report, null, con);
            JasperViewer.viewReport(print, false);
        } catch (ValidationException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Failed to generate report from {}", reportResourcePath, e);
            throw new DatabaseException("Failed to generate report from: " + reportResourcePath, e);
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
