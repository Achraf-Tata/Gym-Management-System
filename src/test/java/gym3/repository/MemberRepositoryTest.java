package gym3.repository;

import gym3.exception.ValidationException;
import gym3.model.IncomeSummary;
import gym3.model.domain.Member;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberRepositoryTest {

    @Test
    void performsCrudOperationsAndHandlesMissingIdsSafely() throws Exception {
        try (var database = new RepositoryTestDatabase()) {
            MemberRepository repository = new JdbcMemberRepository(database.jdbcHelper());

            Member member = Member.builder()
                    .memberId("M-101")
                    .name("Sanaa")
                    .email("sanaa@gym.com")
                    .address("Rabat")
                    .phone("0611223344")
                    .gender("Female")
                    .schedule("8am - 10am")
                    .startDate(LocalDate.of(2026, 3, 1))
                    .endDate(LocalDate.of(2026, 3, 31))
                    .price("1500.0")
                    .status("Due")
                    .picture("")
                    .build();

            assertThat(repository.save(member)).isTrue();
            assertThat(repository.findByMemberId("M-101")).isPresent();
            assertThat(repository.findByMemberId("  ")).isEmpty();
            assertThat(repository.findAll()).hasSize(1);

            Member updated = Member.builder()
                    .memberId("M-101")
                    .name("Sanaa B")
                    .email("sanaa.b@gym.com")
                    .address("Casablanca")
                    .phone("0699887766")
                    .gender("Female")
                    .schedule("10am - 12pm")
                    .startDate(LocalDate.of(2026, 3, 1))
                    .endDate(LocalDate.of(2026, 4, 15))
                    .price("2250.0")
                    .status("Paid")
                    .picture("photo.png")
                    .build();

            assertThat(repository.update(updated)).isTrue();
            assertThat(repository.findByMemberId("M-101")).get().satisfies(found -> {
                assertThat(found.name()).isEqualTo("Sanaa B");
                assertThat(found.status()).isEqualTo("Paid");
                assertThat(found.picture()).isEqualTo("photo.png");
            });

            assertThat(repository.deleteByMemberId("M-101")).isTrue();
            assertThat(repository.deleteByMemberId("M-101")).isFalse();
            assertThat(repository.deleteByMemberId(null)).isFalse();
        }
    }

    @Test
    void computesPaidTotalsDueIdsAndIncomeChartSummaries() throws Exception {
        try (var database = new RepositoryTestDatabase()) {
            MemberRepository repository = new JdbcMemberRepository(database.jdbcHelper());

            repository.save(Member.builder()
                    .memberId("M-1").name("Adam").email("adam@gym.com")
                    .startDate(LocalDate.of(2026, 1, 5)).endDate(LocalDate.of(2026, 2, 4))
                    .price("1500.0").status("Paid").build());
            repository.save(Member.builder()
                    .memberId("M-2").name("Lina").email("lina@gym.com")
                    .startDate(LocalDate.of(2026, 1, 5)).endDate(LocalDate.of(2026, 1, 15))
                    .price("500.0").status("Paid").build());
            repository.save(Member.builder()
                    .memberId("M-3").name("Youssef").email("youssef@gym.com")
                    .startDate(LocalDate.of(2026, 1, 10)).endDate(LocalDate.of(2026, 2, 9))
                    .price("1500.0").status("Due").build());

            assertThat(repository.countPaidMembers()).isEqualTo(2);
            assertThat(repository.sumPaidMemberPrices()).isEqualTo(2000.0);
            assertThat(repository.findMemberIdsByStatus("Due")).containsExactly("M-3");
            assertThat(repository.findMemberIdsByStatus(" ")).isEmpty();
            assertThat(repository.findNameByMemberId("M-3")).isEqualTo("Youssef");
            assertThat(repository.findPriceByNameAndMemberId("Youssef", "M-3")).isEqualTo(1500.0);
            assertThat(repository.findEmailByMemberId("M-3")).isEqualTo("youssef@gym.com");

            assertThat(repository.updateStatus("M-3", "Paid")).isTrue();
            assertThat(repository.countPaidMembers()).isEqualTo(3);

            List<IncomeSummary> chart = repository.findIncomeByStartDate(1);
            assertThat(chart).hasSize(1);
            assertThat(chart.get(0).date()).isEqualTo("2026-01-05");
            assertThat(chart.get(0).total()).isEqualTo(2000.0);

            assertThatThrownBy(() -> repository.findIncomeByStartDate(0))
                    .isInstanceOf(ValidationException.class);
            assertThatThrownBy(() -> repository.save(null))
                    .isInstanceOf(ValidationException.class);
        }
    }
}
