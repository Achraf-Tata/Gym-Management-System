package gym3.model.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class GymAccountTest {
    @Test
    void readsIdentityFromEveryAccountTypeThroughTheSameContract() {
        Member member = new Member("member@example.com", 42, "M-42", "Member Name",
                "North", "0612345678", "Female", "Morning", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1),
                "100.0", "Active", "");
        Coach coach = new Coach("C-5", "Coach Name", "South", "Male", "0623456789",
                "Active", "");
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
