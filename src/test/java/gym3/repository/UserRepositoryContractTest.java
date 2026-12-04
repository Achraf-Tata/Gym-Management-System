package gym3.repository;

import gym3.exception.DatabaseException;
import gym3.exception.ValidationException;
import gym3.model.User;
import gym3.model.domain.Admin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

abstract class UserRepositoryContractTest {
    private static final String EMAIL = "account@example.com";
    private UserRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        repository = createRepository();
    }

    protected abstract UserRepository createRepository() throws Exception;

    @Test
    void missingAccountsHaveEmptyLookupsAndNoWrites() {
        assertThat(repository.findByEmail(EMAIL)).isEmpty();
        assertThat(repository.findByEmail(null)).isEmpty();
        assertThat(repository.findByEmail(" ")).isEmpty();
        assertThat(repository.findProfileByEmail(EMAIL)).isEmpty();
        assertThat(repository.findUsernameByEmail(EMAIL)).isNull();
        assertThat(repository.replacePassword(new User("Taylor", EMAIL, "original"), "replacement")).isFalse();
        assertThat(repository.delete(EMAIL)).isFalse();
        assertThat(repository.delete(null)).isFalse();
    }

    @Test
    void duplicateEmailReturnsFalseAndKeepsTheFirstAccount() {
        assertThat(repository.save(new User("Taylor", EMAIL, "original"))).isTrue();
        assertThat(repository.save(new User("Jordan", EMAIL, "replacement"))).isFalse();

        assertThat(repository.findProfileByEmail(EMAIL)).contains(new Admin("Taylor", EMAIL));
        assertThat(repository.findByEmail(EMAIL).map(User::getPassword)).contains("original");
    }

    @Test
    void readsIndependentValuesAndDeletesTheAccountOnce() {
        User original = new User("Taylor", EMAIL, "original");
        assertThat(repository.save(original)).isTrue();
        original.setUsername("Changed after save");
        User fetched = repository.findByEmail(EMAIL).orElseThrow();
        assertThat(fetched.getUsername()).isEqualTo("Taylor");
        fetched.setUsername("Changed after lookup");
        assertThat(repository.findUsernameByEmail(EMAIL)).isEqualTo("Taylor");

        assertThat(repository.delete(EMAIL)).isTrue();
        assertThat(repository.delete(EMAIL)).isFalse();
        assertThat(repository.findProfileByEmail(EMAIL)).isEmpty();
    }

    @Test
    void passwordReplacementRequiresAnExactMatchOfTheStoredValue() {
        assertThat(repository.save(new User("Taylor", EMAIL, "original"))).isTrue();
        assertThat(repository.replacePassword(new User("Taylor", EMAIL, "Original"), "replacement")).isFalse();

        User snapshot = repository.findByEmail(EMAIL).orElseThrow();
        assertThat(repository.replacePassword(snapshot, "replacement")).isTrue();
        assertThat(repository.replacePassword(snapshot, "stale attempt")).isFalse();
        assertThat(repository.findByEmail(EMAIL).map(User::getPassword)).contains("replacement");
    }

    @Test
    void aFailedConstraintIsDistinguishedFromADuplicate() {
        assertThatThrownBy(() -> repository.save(null)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> repository.save(new User(null, EMAIL, "original")))
                .isInstanceOf(DatabaseException.class);
        assertThat(repository.findByEmail(EMAIL)).isEmpty();
    }
}
