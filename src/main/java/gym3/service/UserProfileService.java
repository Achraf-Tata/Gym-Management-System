package gym3.service;

import gym3.config.ServiceFactory;
import gym3.exception.ValidationException;
import gym3.model.domain.Admin;
import gym3.repository.UserRepository;

import java.util.Optional;

public final class UserProfileService {
    private final UserRepository users;

    public UserProfileService() {
        this(ServiceFactory.repositories().userRepository());
    }

    public UserProfileService(UserRepository users) {
        if (users == null) {
            throw new ValidationException("UserRepository cannot be null");
        }
        this.users = users;
    }

    public Optional<Admin> findProfile(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return users.findProfileByEmail(email);
    }

    public boolean deleteAccount(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return users.delete(email);
    }
}
