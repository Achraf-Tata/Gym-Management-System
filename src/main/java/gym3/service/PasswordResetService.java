package gym3.service;

import gym3.config.ServiceFactory;
import gym3.exception.ValidationException;
import gym3.repository.UserRepository;
import gym3.service.notification.NotificationChannel;
import gym3.service.notification.NotificationFactory;
import gym3.service.notification.NotificationSender;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

public final class PasswordResetService {
    public enum DeliveryResult {
        SENT, ACCOUNT_NOT_FOUND, EMAIL_UNAVAILABLE
    }

    private static final Duration CODE_LIFETIME = Duration.ofMinutes(10);
    private static final int MAX_ATTEMPTS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository users;
    private final NotificationSender notificationSender;
    private final AuthService authService;
    private final Clock clock;

    private String email;
    private String code;
    private Instant expiresAt;
    private int remainingAttempts;
    private boolean verified;

    public PasswordResetService() {
        this(ServiceFactory.repositories().userRepository(),
                new NotificationFactory().create(NotificationChannel.EMAIL),
                Clock.systemUTC());
    }

    PasswordResetService(UserRepository users, NotificationSender notificationSender, Clock clock) {
        this(users, notificationSender, new AuthService(users, notificationSender), clock);
    }

    public PasswordResetService(UserRepository users, NotificationSender notificationSender,
                                AuthService authService, Clock clock) {
        if (users == null || notificationSender == null || authService == null || clock == null) {
            throw new ValidationException("PasswordResetService dependencies cannot be null");
        }
        this.users = users;
        this.notificationSender = notificationSender;
        this.authService = authService;
        this.clock = clock;
    }

    public DeliveryResult sendCode(String requestedEmail) {
        cancel();
        if (requestedEmail == null || requestedEmail.isBlank()) {
            return DeliveryResult.ACCOUNT_NOT_FOUND;
        }
        var profile = users.findProfileByEmail(requestedEmail);
        if (profile.isEmpty()) {
            return DeliveryResult.ACCOUNT_NOT_FOUND;
        }
        String recipient = profile.get().email();
        String otp = Integer.toString(100000 + RANDOM.nextInt(900000));
        if (!notificationSender.sendOtp(recipient, otp)) {
            return DeliveryResult.EMAIL_UNAVAILABLE;
        }
        email = recipient;
        code = otp;
        expiresAt = clock.instant().plus(CODE_LIFETIME);
        remainingAttempts = MAX_ATTEMPTS;
        return DeliveryResult.SENT;
    }

    public boolean verifyCode(String enteredCode) {
        if (!hasActiveCode() || verified || enteredCode == null) {
            return false;
        }
        if (!code.equals(enteredCode)) {
            if (--remainingAttempts == 0) {
                cancel();
            }
            return false;
        }
        verified = true;
        code = null;
        return true;
    }

    public boolean resetPassword(String newPassword) {
        if (!hasActiveCode() || !verified || newPassword == null || newPassword.isBlank()) {
            return false;
        }
        boolean updated = authService.resetPassword(email, newPassword);
        cancel();
        return updated;
    }

    public void cancel() {
        email = null;
        code = null;
        expiresAt = null;
        remainingAttempts = 0;
        verified = false;
    }

    private boolean hasActiveCode() {
        return expiresAt != null && clock.instant().isBefore(expiresAt);
    }
}
