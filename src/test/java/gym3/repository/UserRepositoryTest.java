package gym3.repository;

import gym3.exception.ValidationException;
import gym3.model.User;
import gym3.model.domain.Admin;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserRepositoryTest {

    @Test
    void savesFindsProfileAndRejectsDuplicateEmails() throws Exception {
        try (var database = new RepositoryTestDatabase()) {
            UserRepository repository = new JdbcUserRepository(database.jdbcHelper());

            User account = new User("Samir", "samir@gym.com", "$2a$10$hashvalue");
            assertThat(repository.save(account)).isTrue();
            assertThat(repository.save(new User("Duplicate", "samir@gym.com", "other"))).isFalse();

            assertThat(repository.findByEmail("samir@gym.com")).get().satisfies(found -> {
                assertThat(found.getUsername()).isEqualTo("Samir");
                assertThat(found.getPassword()).isEqualTo("$2a$10$hashvalue");
            });
            assertThat(repository.findProfileByEmail("samir@gym.com"))
                    .contains(new Admin("Samir", "samir@gym.com"));
            assertThat(repository.findByEmail(" ")).isEmpty();
            assertThat(repository.findProfileByEmail(null)).isEmpty();
        }
    }

    @Test
    void replacesPasswordOnlyWhenPreviousPasswordMatchesAndDeletesCleanly() throws Exception {
        try (var database = new RepositoryTestDatabase()) {
            UserRepository repository = new JdbcUserRepository(database.jdbcHelper());

            User stored = new User("Nadia", "nadia@gym.com", "Secret123");
            repository.save(stored);

            assertThat(repository.replacePassword(new User("Nadia", "nadia@gym.com", "secret123"), "NewHash"))
                    .isFalse();
            assertThat(repository.replacePassword(stored, "NewHash"))
                    .isTrue();
            assertThat(repository.findByEmail("nadia@gym.com").orElseThrow().getPassword())
                    .isEqualTo("NewHash");

            assertThat(repository.delete("nadia@gym.com")).isTrue();
            assertThat(repository.delete("nadia@gym.com")).isFalse();
            assertThat(repository.delete("  ")).isFalse();

            assertThatThrownBy(() -> repository.save(null)).isInstanceOf(ValidationException.class);
            assertThatThrownBy(() -> repository.replacePassword(stored, " ")).isInstanceOf(ValidationException.class);
        }
    }
}
