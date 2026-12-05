package gym3.util;

import gym3.service.report.ReportData;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.swing.JRViewer;
import net.sf.jasperreports.view.JRSaveContributor;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ReportPreview {
    @FunctionalInterface
    public interface SaveAction {
        void save(String extension, OutputStream out);
    }

    private ReportPreview() {
    }

    public static void show(ReportData data, List<String> formats, SaveAction action) {
        SwingUtilities.invokeLater(() -> {
            var frame = new JFrame("Report preview");
            frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            frame.setContentPane(new Viewer(data.print(), formats, action));
            frame.setSize(900, 650);
            frame.setLocationByPlatform(true);
            frame.setVisible(true);
        });
    }

    private static final class Viewer extends JRViewer {
        private Viewer(JasperPrint report, List<String> formats, SaveAction action) {
            super(report);
            List<JRSaveContributor> options = new ArrayList<>();
            for (String extension : formats) {
                options.add(new SaveOption(this, extension, action));
            }
            for (JRSaveContributor existing : tlbToolBar.getSaveContributors()) {
                if (formats.stream().noneMatch(extension -> existing.accept(new File("report." + extension)))) {
                    options.add(existing);
                }
            }
            tlbToolBar.setSaveContributors(options.toArray(JRSaveContributor[]::new));
        }
    }

    private static final class SaveOption extends JRSaveContributor {
        private final JRViewer viewer;
        private final String extension;
        private final FileNameExtensionFilter filter;
        private final SaveAction action;

        private SaveOption(JRViewer viewer, String extension, SaveAction action) {
            this.viewer = viewer;
            this.extension = extension;
            this.filter = new FileNameExtensionFilter(
                    extension.toUpperCase(Locale.ROOT) + " (*." + extension + ")", extension);
            this.action = action;
        }

        @Override
        public boolean accept(File file) {
            return filter.accept(file);
        }

        @Override
        public String getDescription() {
            return filter.getDescription();
        }

        @Override
        public void save(JasperPrint report, File file) throws JRException {
            Path target = file.toPath().toAbsolutePath();
            if (!accept(file)) {
                target = target.resolveSibling(target.getFileName() + "." + extension);
            }
            if (Files.isDirectory(target)) {
                throw new JRException("Choose a file name for the report.");
            }

            boolean replace = Files.exists(target);
            if (replace && JOptionPane.showConfirmDialog(viewer,
                    "Replace " + target.getFileName() + "?", "Save report",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }

            try {
                Path temporary = Files.createTempFile(target.getParent(), ".report-", ".tmp");
                try {
                    try (OutputStream stream = Files.newOutputStream(temporary)) {
                        action.save(extension, stream);
                    }
                    if (replace) {
                        Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
                    } else {
                        Files.move(temporary, target);
                    }
                } finally {
                    Files.deleteIfExists(temporary);
                }
            } catch (IOException | RuntimeException e) {
                throw new JRException("Could not save the report.", e);
            }
        }
    }
}
