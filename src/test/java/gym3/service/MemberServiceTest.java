package gym3.service;

import gym3.model.domain.Member;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class MemberServiceTest {
    @Test
    void tableSearchMatchesDisplayedIdsAndDatesAndHandlesMissingFields() {
        Member member = Member.builder()
                .memberId("M-42")
                .name("Taylor")
                .databaseId(42)
                .address("North")
                .startDate(LocalDate.of(2026, 2, 1))
                .status("Due")
                .build();
        MemberService service = new MemberService();

        assertThat(service.matchesMemberSearch(member, "m-42")).isTrue();
        assertThat(service.matchesMemberSearch(member, "NORTH")).isTrue();
        assertThat(service.matchesPaymentSearch(member, "42")).isTrue();
        assertThat(service.matchesPaymentSearch(member, "2026-02")).isTrue();
        assertThat(service.matchesPaymentSearch(member, "DUe")).isTrue();
        assertThat(service.matchesPaymentSearch(member, "north")).isFalse();
        assertThat(service.matchesPaymentSearch(member, "no match")).isFalse();
        assertThat(service.matchesMemberSearch(member, " ")).isTrue();
    }
}
