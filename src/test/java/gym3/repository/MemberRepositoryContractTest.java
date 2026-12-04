package gym3.repository;

import gym3.exception.DatabaseException;
import gym3.exception.ValidationException;
import gym3.model.IncomeSummary;
import gym3.model.domain.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

abstract class MemberRepositoryContractTest {
    private MemberRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        repository = createRepository();
    }

    protected abstract MemberRepository createRepository() throws Exception;

    @Test
    void queryListsAreImmutableSnapshots() {
        var members = repository.findAll();
        repository.save(member("M-1", "Taylor", "Paid", "2026-01-01", "15"));

        assertThat(members).isEmpty();
        assertThatThrownBy(() -> repository.findAll().clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> repository.findMemberIdsByStatus("Paid").clear())
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> repository.findIncomeByStartDate(1).clear())
                .isInstanceOf(UnsupportedOperationException.class);
        assertThat(repository.findByMemberId("M-1")).isPresent();
    }

    @Test
    void missingMembersHaveEmptyLookupsAndNoWrites() {
        assertThat(repository.findAll()).isEmpty();
        assertThat(repository.findByMemberId("M-1")).isEmpty();
        assertThat(repository.findByMemberId(null)).isEmpty();
        assertThat(repository.findByMemberId(" ")).isEmpty();
        assertThat(repository.findEmailByMemberId("M-1")).isNull();
        assertThat(repository.findNameByMemberId("M-1")).isNull();
        assertThat(repository.findPriceByNameAndMemberId("Taylor", "M-1")).isNull();
        assertThat(repository.deleteByMemberId("M-1")).isFalse();
        assertThat(repository.deleteByMemberId(null)).isFalse();
        assertThat(repository.update(member("M-1", "Taylor", "Due", "2026-01-01", "15"))).isFalse();
        assertThat(repository.updateStatus("M-1", "Paid")).isFalse();
    }

    @Test
    void duplicateMemberIdRaisesADatabaseExceptionAndKeepsTheFirstMember() {
        assertThat(repository.save(member("M-1", "Taylor", "Due", "2026-01-01", "15"))).isTrue();

        assertThatThrownBy(() -> repository.save(member("M-1", "Jordan", "Paid", "2026-01-02", "20")))
                .isInstanceOf(DatabaseException.class);
        assertThat(repository.findAll()).extracting(Member::name).containsExactly("Taylor");
    }

    @Test
    void updatingKeepsTheDatabaseIdAndDeletingRemovesTheMember() {
        assertThat(repository.save(member("M-1", "Taylor", "Due", "2026-01-01", null))).isTrue();
        Member saved = repository.findByMemberId("M-1").orElseThrow();
        assertThat(saved.id()).isPositive();
        assertThat(saved.price()).isNull();
        assertThat(saved.picture()).isEmpty();

        assertThat(repository.update(member("M-1", "Jordan", "Due", "2026-01-02", "20"))).isTrue();
        assertThat(repository.updateStatus("M-1", "Paid")).isTrue();
        Member updated = repository.findByMemberId("M-1").orElseThrow();
        assertThat(updated.id()).isEqualTo(saved.id());
        assertThat(updated.name()).isEqualTo("Jordan");
        assertThat(updated.status()).isEqualTo("Paid");
        assertThat(updated.startDate()).isEqualTo(LocalDate.of(2026, 1, 2));
        assertThat(updated.endDate()).isEqualTo(LocalDate.of(2026, 2, 1));
        assertThat(updated.price()).isEqualTo("20.0");
        assertThat(repository.findPriceByNameAndMemberId("Jordan", "M-1")).isEqualTo(20.0);
        assertThat(repository.findEmailByMemberId("M-1")).isEqualTo("member@example.com");

        assertThat(repository.deleteByMemberId("M-1")).isTrue();
        assertThat(repository.deleteByMemberId("M-1")).isFalse();
        assertThat(repository.findByMemberId("M-1")).isEmpty();
    }

    @Test
    void keepsAbsentDatesOnExistingMemberRecords() {
        Member undated = Member.builder().memberId("M-1").name("Taylor").build();
        assertThat(repository.save(undated)).isTrue();
        Member saved = repository.findByMemberId("M-1").orElseThrow();
        assertThat(saved.startDate()).isNull();
        assertThat(saved.endDate()).isNull();
    }

    @Test
    void totalsAndIncomeGroupsUsePaidMembers() {
        assertThat(repository.countPaidMembers()).isZero();
        assertThat(repository.sumPaidMemberPrices()).isZero();
        assertThat(repository.findIncomeByStartDate(2)).isEmpty();
        repository.save(member("M-1", "Taylor", "Paid", "2026-01-02", "15.5"));
        repository.save(member("M-2", "Jordan", "Paid", "2026-01-01", "10"));
        repository.save(member("M-3", "Casey", "Paid", "2026-01-01", "5"));
        repository.save(member("M-4", "Riley", "Due", "2026-01-01", "99"));

        assertThat(repository.countPaidMembers()).isEqualTo(3);
        assertThat(repository.sumPaidMemberPrices()).isEqualTo(30.5);
        assertThat(repository.findIncomeByStartDate(2)).containsExactly(
                new IncomeSummary("2026-01-01", 15.0),
                new IncomeSummary("2026-01-02", 15.5));
        assertThat(repository.findIncomeByStartDate(1)).containsExactly(new IncomeSummary("2026-01-01", 15.0));
        assertThat(repository.findMemberIdsByStatus("Due")).containsExactly("M-4");
    }

    @Test
    void invalidArgumentsRaiseValidationExceptions() {
        assertThatThrownBy(() -> repository.save(null)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> repository.update(null)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> repository.updateStatus("M-1", "")).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> repository.findIncomeByStartDate(0)).isInstanceOf(ValidationException.class);
    }

    private static Member member(String id, String name, String status, String startDate, String price) {
        return Member.builder()
                .memberId(id)
                .name(name)
                .email("member@example.com")
                .address("North")
                .startDate(LocalDate.parse(startDate))
                .endDate(LocalDate.of(2026, 2, 1))
                .price(price)
                .status(status)
                .build();
    }
}
