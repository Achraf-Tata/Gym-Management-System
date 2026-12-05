package gym3.service.report;

import gym3.config.DatabaseConnectionManager;
import gym3.exception.ReportException;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRTextElement;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.xml.JRXmlLoader;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class JasperReportLoader implements ReportLoader {
    @Override
    public ReportData load(String resourcePath, Map<String, Object> parameters) {
        try (InputStream template = getClass().getResourceAsStream(resourcePath)) {
            if (template == null) {
                throw new IOException("Report template not found: " + resourcePath);
            }

            var design = JRXmlLoader.load(template);
            design.setProperty(JRTextElement.PROPERTY_PRINT_KEEP_FULL_TEXT, "true");
            var report = JasperCompileManager.compileReport(design);
            try (Connection connection = DatabaseConnectionManager.getInstance().getConnection()) {
                return new ReportData(JasperFillManager.fillReport(report, new HashMap<>(parameters), connection));
            }
        } catch (IOException | SQLException | JRException e) {
            throw new ReportException("Could not prepare report " + resourcePath, e);
        }
    }
}
