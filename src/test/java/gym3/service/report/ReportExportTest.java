package gym3.service.report;

import com.lowagie.text.pdf.PdfReader;
import gym3.config.DatabaseConnectionManager;
import gym3.exception.ValidationException;
import gym3.model.domain.Coach;
import gym3.model.domain.Member;
import gym3.repository.CoachRepository;
import gym3.repository.JdbcMemberRepository;
import gym3.service.ReportService;
import net.sf.jasperreports.engine.JasperPrint;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.ZipInputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReportExportTest {
    private static final String MEMBER_ID = "M'01";
    private static final String MEMBER_NAME = "Mina, Test";
    private static final String OTHER_MEMBER = "Other Member";
    private final ReportService reports = new ReportService();

    @BeforeEach
    void setUp() throws Exception {
        DatabaseConnectionManager.resetInstance();
        var database = DatabaseConnectionManager.getInstance("application-account-test.properties");
        // Keep this connection open until teardown so the in-memory database stays available.
        try (var schema = new InputStreamReader(
                Objects.requireNonNull(getClass().getResourceAsStream("/db/schema.sql")), StandardCharsets.UTF_8)) {
            RunScript.execute(database.getConnection(), schema);
        }
        var coaches = new CoachRepository();
        var members = new JdbcMemberRepository();
        Coach coach = Coach.builder()
                .coachId("C01")
                .name("Émilie Coach")
                .address("North")
                .gender("Female")
                .phone("0612345678")
                .status("Active")
                .build();
        assertThat(coaches.save(coach)).isTrue();
        assertThat(members.save(member(MEMBER_ID, MEMBER_NAME))).isTrue();
        assertThat(members.save(member("M02", OTHER_MEMBER))).isTrue();
    }

    @AfterEach
    void tearDown() {
        DatabaseConnectionManager.resetInstance();
    }

    @Test
    void allReportsCanBeExportedAsPdfCsvExcelAndHtml() throws Exception {
        checkFormats(ReportType.COACH_LIST, null, "Émilie Coach");
        checkFormats(ReportType.MEMBER_LIST, null, MEMBER_NAME);
        checkFormats(ReportType.PAYMENT_RECEIPT, MEMBER_ID, MEMBER_NAME);
    }

    @Test
    void receiptUsesTheExactMemberIdAndCsvQuotesCommas() throws Exception {
        ReportData receipt = reports.prepare(ReportType.PAYMENT_RECEIPT, MEMBER_ID);
        String csv = new String(export(receipt, "csv"), StandardCharsets.UTF_8);
        assertThat(csv)
                .startsWith("\uFEFFEmail,Member ID,Name,Address,Phone,Gender,Schedule,Start Date,End Date,Price,Status")
                .contains(MEMBER_ID, "\"Mina, Test\"")
                .doesNotContain(OTHER_MEMBER, "The Fitness Club");

        ReportData list = reports.prepare(ReportType.MEMBER_LIST, null);
        assertThat(new String(export(list, "csv"), StandardCharsets.UTF_8)).contains(OTHER_MEMBER);
    }

    @Test
    void registeredFormatsWorkWithoutChangingTheService() throws Exception {
        var exporters = new ReportExporterRegistry();
        var service = new ReportService(new ReportFactory(), exporters);
        var data = new ReportData(new JasperPrint());
        var received = new AtomicReference<ReportData>();
        assertThatThrownBy(() -> service.export(data, "txt", new ByteArrayOutputStream()))
                .isInstanceOf(ValidationException.class);
        exporters.register("txt", (report, output) -> received.set(report));
        assertThat(exporters.formats()).containsExactly("pdf", "csv", "xlsx", "html", "txt");

        service.export(data, "TXT", new ByteArrayOutputStream());

        assertThat(received.get()).isSameAs(data);
    }

    private void checkFormats(ReportType type, String parameter, String name) throws Exception {
        ReportData data = reports.prepare(type, parameter);
        PdfReader pdf = new PdfReader(export(data, "pdf"));
        try {
            assertThat(pdf.getNumberOfPages()).isPositive();
        } finally {
            pdf.close();
        }

        String csv = new String(export(data, "csv"), StandardCharsets.UTF_8);
        assertThat(csv).contains(name);
        assertThat(workbookCells(export(data, "xlsx"))).contains(name);
        String html = new String(export(data, "html"), StandardCharsets.UTF_8);
        assertThat(html).contains("<html", "<table");
        assertThat(html.replace("<br/>", " ").replaceAll("\\s+", " ")).contains(name);
    }

    private byte[] export(ReportData data, String extension) throws Exception {
        var output = new ByteArrayOutputStream();
        reports.export(data, extension, output);
        return output.toByteArray();
    }

    private String workbookCells(byte[] workbook) throws Exception {
        StringBuilder cells = new StringBuilder();
        boolean hasSheet = false;
        try (var zip = new ZipInputStream(new ByteArrayInputStream(workbook))) {
            for (var entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                String path = entry.getName();
                if (path.startsWith("xl/worksheets/sheet") && path.endsWith(".xml")) {
                    hasSheet = true;
                    cells.append(new String(zip.readAllBytes(), StandardCharsets.UTF_8));
                } else if (path.equals("xl/sharedStrings.xml")) {
                    cells.append(new String(zip.readAllBytes(), StandardCharsets.UTF_8));
                }
            }
        }
        assertThat(hasSheet).isTrue();
        return cells.toString();
    }

    private Member member(String id, String name) {
        return Member.builder()
                .memberId(id)
                .name(name)
                .email("demo@example.com")
                .address("North")
                .phone("0612345678")
                .gender("Female")
                .schedule("8am - 10am")
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 31))
                .price("100")
                .status("Paid")
                .build();
    }
}
