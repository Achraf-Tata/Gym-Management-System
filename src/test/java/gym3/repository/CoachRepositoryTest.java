package gym3.repository;

import gym3.model.domain.Coach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CoachRepositoryTest {
    @Test
    void onlyCountsCoachesWithTheActiveLabel() throws Exception {
        try (var database = new RepositoryTestDatabase()) {
            var repository = new CoachRepository(database.jdbcHelper());
            repository.save(new Coach("C-1", "Taylor", null, null, null, "Active", null));
            repository.save(new Coach("C-2", "Jordan", null, null, null, "Inactive", null));

            assertThat(repository.countActiveCoaches()).isEqualTo(1);
        }
    }
}
