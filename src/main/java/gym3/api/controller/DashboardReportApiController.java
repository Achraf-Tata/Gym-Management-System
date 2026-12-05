package gym3.api.controller;

import gym3.api.dto.DashboardSummaryResponse;
import gym3.exception.ValidationException;
import gym3.service.*;
import gym3.service.report.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;

@RestController
@RequestMapping("/api")
public class DashboardReportApiController {

    private final MemberService memberService;
    private final CoachService coachService;
    private final ReportService reportService;

    public DashboardReportApiController(MemberService memberService, CoachService coachService,
                                        ReportService reportService) {
        this.memberService = memberService;
        this.coachService = coachService;
        this.reportService = reportService;
    }

    @GetMapping("/dashboard/summary")
    public DashboardSummaryResponse getSummary(@RequestParam(name = "limit", defaultValue = "10") int limit) {
        if (limit <= 0) {
            throw new ValidationException("Limit must be positive.");
        }
        return new DashboardSummaryResponse(
                memberService.countPaidMembers(),
                coachService.countActiveCoaches(),
                memberService.sumPaidRevenue(),
                memberService.getIncomeByStartDate(limit)
        );
    }

    @GetMapping("/reports/{type}")
    public ResponseEntity<byte[]> exportReport(
            @PathVariable("type") ReportType type,
            @RequestParam(name = "format", defaultValue = "pdf") String format,
            @RequestParam(name = "memberId", required = false) String memberId) {
        String ext = format.trim().toLowerCase();
        ReportData reportData = reportService.prepare(type, memberId);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        reportService.export(reportData, ext, out);

        String filename = type.name().toLowerCase() + "." + ext;
        return ResponseEntity.ok()
                .contentType(getMediaType(ext))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(out.toByteArray());
    }

    private MediaType getMediaType(String ext) {
        if ("pdf".equals(ext)) {
            return MediaType.APPLICATION_PDF;
        }
        if ("csv".equals(ext)) {
            return MediaType.parseMediaType("text/csv");
        }
        if ("xlsx".equals(ext)) {
            return MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        }
        if ("html".equals(ext)) {
            return MediaType.TEXT_HTML;
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }
}
