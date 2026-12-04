package gym3.repository;

import gym3.model.domain.Coach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CoachRepositoryTest {
    @Test
    void onlyCountsCoachesWithTheActiveLabel() throws Exception {
        try (var database = new RepositoryTestDatabase()) {
            var repository = new CoachRepository(database.jdbcHelper());
            repository.save(Coach.builder().coachId("C-1").name("Taylor").status("Active").build());
            repository.save(Coach.builder().coachId("C-2").name("Jordan").status("Inactive").build());

            assertThat(repository.countActiveCoaches()).isEqualTo(1);
        }
    }
}
