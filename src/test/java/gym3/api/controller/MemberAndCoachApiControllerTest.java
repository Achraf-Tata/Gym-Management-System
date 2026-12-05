package gym3.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import gym3.api.dto.*;
import gym3.api.exception.GlobalExceptionHandler;
import gym3.exception.ValidationException;
import gym3.model.domain.*;
import gym3.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {MemberApiController.class, CoachApiController.class})
@Import(GlobalExceptionHandler.class)
class MemberAndCoachApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MemberService memberService;

    @MockBean
    private CoachService coachService;

    @Test
    void listMembersReturnsMembersWithMembershipState() throws Exception {
        Member member = Member.builder()
                .databaseId(1)
                .memberId("MID-1")
                .name("Alice")
                .email("alice@gym.com")
                .address("123 Main St")
                .phone("0600000001")
                .gender("Female")
                .schedule("8am - 10am")
                .startDate(LocalDate.now().minusDays(5))
                .endDate(LocalDate.now().plusDays(25))
                .price("150.0")
                .status("Paid")
                .build();
        when(memberService.findAll()).thenReturn(List.of(member));

        mockMvc.perform(get("/api/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].memberId").value("MID-1"))
                .andExpect(jsonPath("$[0].name").value("Alice"))
                .andExpect(jsonPath("$[0].membershipState").isNotEmpty());
    }

    @Test
    void createMemberReturnsCreated() throws Exception {
        when(memberService.addMember(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(true);

        MemberRequest request = new MemberRequest(
                "bob@gym.com", "MID-2", "Bob", "North Ave", "0600000002",
                "Male", "8am - 10am", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                "Unpaid", "");

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Member created successfully."));
    }

    @Test
    void createMemberReturnsBadRequestOnValidationFailure() throws Exception {
        when(memberService.addMember(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new ValidationException("Email is required"));

        MemberRequest request = new MemberRequest(
                "", "MID-2", "Bob", "North Ave", "0600000002",
                "Male", "8am - 10am", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                "Unpaid", "");

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email is required"));
    }

    @Test
    void calculatePriceSupportsAddOns() throws Exception {
        var expectedAddOns = new MemberService.MembershipAddOns(true, true, false, false);
        when(memberService.calculateMembershipPrice(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), expectedAddOns))
                .thenReturn(1900.0);

        mockMvc.perform(get("/api/members/price")
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2026-12-31")
                        .param("personalTrainer", "true")
                        .param("locker", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(1900.0));
    }

    @Test
    void listCoachesReturnsCoaches() throws Exception {
        Coach coach = Coach.builder()
                .coachId("CID-1")
                .name("Coach Sara")
                .address("Center")
                .gender("Female")
                .phone("0611111111")
                .status("Active")
                .build();
        when(coachService.findAll()).thenReturn(List.of(coach));

        mockMvc.perform(get("/api/coaches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].coachId").value("CID-1"))
                .andExpect(jsonPath("$[0].name").value("Coach Sara"));
    }

    @Test
    void deleteCoachReturnsNoContentWhenDeleted() throws Exception {
        when(coachService.deleteCoach("CID-1")).thenReturn(true);

        mockMvc.perform(delete("/api/coaches/CID-1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteCoachReturnsNotFoundWhenMissing() throws Exception {
        when(coachService.deleteCoach("CID-99")).thenReturn(false);

        mockMvc.perform(delete("/api/coaches/CID-99"))
                .andExpect(status().isNotFound());
    }
}
