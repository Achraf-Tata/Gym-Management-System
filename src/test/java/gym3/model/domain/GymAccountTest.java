package gym3.model.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class GymAccountTest {
    @Test
    void readsIdentityFromEveryAccountTypeThroughTheSameContract() {
        Member member = Member.builder()
                .memberId("M-42")
                .name("Member Name")
                .databaseId(42)
                .email("member@example.com")
                .phone("0612345678")
                .gender("Female")
                .endDate(LocalDate.of(2026, 2, 1))
                .build();
        Coach coach = Coach.builder()
                .coachId("C-5")
                .name("Coach Name")
                .gender("Male")
                .phone("0623456789")
                .build();
        Admin admin = new Admin("Admin Name", "admin@example.com");
        List<GymAccount> accounts = List.of(member, coach, admin);

        assertThat(accounts).extracting(GymAccount::accountId, GymAccount::getDisplayName,
                GymAccount::email, GymAccount::phone, GymAccount::gender)
                .containsExactly(
                        tuple("M-42", "Member Name", "member@example.com", "0612345678", "Female"),
                        tuple("C-5", "Coach Name", null, "0623456789", "Male"),
                        tuple("admin@example.com", "Admin Name", "admin@example.com", null, null));
        assertThat(member.id()).isEqualTo(42);
        assertThat(member.memberId()).isEqualTo("M-42");
        assertThat(member.endDate()).isEqualTo(LocalDate.of(2026, 2, 1));
        assertThat(coach.coachId()).isEqualTo("C-5");
    }
}
