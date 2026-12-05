package gym3.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import gym3.api.dto.PaymentProcessRequest;
import gym3.api.exception.GlobalExceptionHandler;
import gym3.model.IncomeSummary;
import gym3.model.payment.*;
import gym3.service.*;
import gym3.service.report.*;
import net.sf.jasperreports.engine.JasperPrint;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {PaymentApiController.class, DashboardReportApiController.class})
@Import(GlobalExceptionHandler.class)
class PaymentAndDashboardApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BillingService billingService;

    @MockBean
    private MemberService memberService;

    @MockBean
    private CoachService coachService;

    @MockBean
    private ReportService reportService;

    @Test
    void calculateTotalReturnsDiscountedAmount() throws Exception {
        when(billingService.calculateTotal(100.0, DiscountType.STUDENT)).thenReturn(85.0);

        mockMvc.perform(get("/api/payments/calculate")
                        .param("baseAmount", "100.0")
                        .param("discountType", "STUDENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.finalTotal").value(85.0));
    }

    @Test
    void processPaymentReturnsReceipt() throws Exception {
        Receipt receipt = Receipt.builder()
                .transactionId("TX-100")
                .memberId("MID-1")
                .memberName("Alice")
                .amountPaid(100.0)
                .totalPrice(85.0)
                .change(15.0)
                .paymentMethod(PaymentMethod.CASH)
                .successful(true)
                .message("Payment completed")
                .build();
        when(billingService.processPayment(any(PaymentRequest.class), eq(DiscountType.STUDENT)))
                .thenReturn(receipt);

        PaymentProcessRequest request = new PaymentProcessRequest(
                "MID-1", "Alice", 100.0, 100.0, PaymentMethod.CASH, DiscountType.STUDENT);

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value("TX-100"))
                .andExpect(jsonPath("$.successful").value(true))
                .andExpect(jsonPath("$.change").value(15.0));
    }

    @Test
    void dashboardSummaryReturnsMetrics() throws Exception {
        when(memberService.countPaidMembers()).thenReturn(12);
        when(coachService.countActiveCoaches()).thenReturn(4);
        when(memberService.sumPaidRevenue()).thenReturn(1800.0);
        when(memberService.getIncomeByStartDate(10))
                .thenReturn(List.of(new IncomeSummary("2026-12-01", 500.0)));

        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paidMembers").value(12))
                .andExpect(jsonPath("$.activeCoaches").value(4))
                .andExpect(jsonPath("$.totalRevenue").value(1800.0))
                .andExpect(jsonPath("$.incomeHistory[0].total").value(500.0));
    }

    @Test
    void exportReportStreamsCsvAttachment() throws Exception {
        ReportData reportData = new ReportData(new JasperPrint());
        when(reportService.prepare(ReportType.MEMBER_LIST, null)).thenReturn(reportData);
        doAnswer(invocation -> {
            OutputStream out = invocation.getArgument(2);
            out.write("ID,Name\nMID-1,Alice\n".getBytes(StandardCharsets.UTF_8));
            return null;
        }).when(reportService).export(eq(reportData), eq("csv"), any(OutputStream.class));

        mockMvc.perform(get("/api/reports/MEMBER_LIST").param("format", "csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"member_list.csv\""))
                .andExpect(content().contentType("text/csv"))
                .andExpect(content().string("ID,Name\nMID-1,Alice\n"));
    }
}
