package gym3.repository;

import gym3.model.User;
import gym3.model.domain.Admin;

import java.util.Optional;

/** Storage operations for sign-in credentials and account profiles. */
public interface UserRepository {
    /** Returns an empty result for a missing, null, or blank email. */
    Optional<User> findByEmail(String email);

    default String findUsernameByEmail(String email) {
        return findByEmail(email).map(User::getUsername).orElse(null);
    }

    Optional<Admin> findProfileByEmail(String email);

    /** Updates the password only if the stored value still matches the supplied account. */
    boolean replacePassword(User user, String passwordHash);

    /** Returns true only when an account was deleted. */
    boolean delete(String email);

    /** Inserts a new account and returns false for a duplicate email. */
    boolean save(User user);
}
