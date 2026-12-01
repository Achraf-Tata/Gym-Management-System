package gym3.service;

import gym3.model.UserProfile;
import gym3.repository.UserRepository;

import java.sql.SQLException;
import java.util.Optional;

public final class UserProfileService {
    private final UserRepository users = new UserRepository();

    public Optional<UserProfile> findProfile(String email) throws SQLException {
        return users.findProfileByEmail(email);
    }

    public boolean deleteAccount(String email) throws SQLException {
        return users.delete(email);
    }
}
