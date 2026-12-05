package gym3.api.controller;

import gym3.api.dto.*;
import gym3.config.ServiceFactory;
import gym3.exception.*;
import gym3.model.SignupDTO;
import gym3.service.*;
import gym3.validator.EmailValidator;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final AuthService authService;
    private final UserProfileService userProfileService;
    private final EmailValidator emailValidator;
    private final ServiceFactory serviceFactory;
    private final Map<String, PasswordResetService> resetSessions = new ConcurrentHashMap<>();

    public AuthApiController(AuthService authService, UserProfileService userProfileService,
                             EmailValidator emailValidator, ServiceFactory serviceFactory) {
        this.authService = authService;
        this.userProfileService = userProfileService;
        this.emailValidator = emailValidator;
        this.serviceFactory = serviceFactory;
    }

    @PostMapping("/login")
    public ResponseEntity<ProfileResponse> login(@Valid @RequestBody LoginRequest request) {
        if (!authService.authenticate(request.email(), request.password())) {
            throw new AuthenticationException("Invalid email or password.");
        }
        ProfileResponse profile = userProfileService.findProfile(request.email().trim())
                .map(ProfileResponse::from)
                .orElseThrow(() -> new EntityNotFoundException("User account not found."));
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiMessage> signup(@Valid @RequestBody SignupRequest request) {
        if (!emailValidator.isValid(request.email())) {
            throw new ValidationException("Invalid email address.");
        }
        boolean created = authService.register(new SignupDTO(
                request.username(),
                request.email(),
                request.password()));
        if (!created) {
            throw new ValidationException("Could not create account.");
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiMessage("Account created successfully."));
    }

    @PutMapping("/change-password")
    public ResponseEntity<ApiMessage> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        boolean updated = authService.changePassword(
                request.email(),
                request.currentPassword(),
                request.newPassword());
        if (!updated) {
            throw new ValidationException("Could not update password. Check your current password and new password.");
        }
        return ResponseEntity.ok(new ApiMessage("Password updated successfully."));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiMessage> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        String key = request.email().trim().toLowerCase();
        PasswordResetService resetService = serviceFactory.passwordResetService();
        PasswordResetService.DeliveryResult result = resetService.sendCode(request.email());

        if (result == PasswordResetService.DeliveryResult.SENT) {
            if (resetSessions.size() >= 1000) {
                resetSessions.clear();
            }
            resetSessions.put(key, resetService);
            return ResponseEntity.ok(new ApiMessage("Verification code sent."));
        }
        if (result == PasswordResetService.DeliveryResult.ACCOUNT_NOT_FOUND) {
            throw new EntityNotFoundException("Account not found for email: " + request.email());
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ApiMessage("Email service is currently unavailable."));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiMessage> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        String key = request.email().trim().toLowerCase();
        PasswordResetService resetService = resetSessions.get(key);
        if (resetService == null || !resetService.verifyCode(request.code())) {
            throw new ValidationException("Invalid or expired verification code.");
        }
        return ResponseEntity.ok(new ApiMessage("Verification code accepted."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiMessage> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        String key = request.email().trim().toLowerCase();
        PasswordResetService resetService = resetSessions.get(key);
        if (resetService == null || !resetService.resetPassword(request.newPassword())) {
            throw new ValidationException("Password reset session is invalid or not verified.");
        }
        resetSessions.remove(key);
        return ResponseEntity.ok(new ApiMessage("Password reset successfully."));
    }

    @GetMapping("/profile")
    public ResponseEntity<ProfileResponse> getProfile(@RequestParam("email") String email) {
        return userProfileService.findProfile(email)
                .map(ProfileResponse::from)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new EntityNotFoundException("Profile not found for email: " + email));
    }

    @DeleteMapping("/account")
    public ResponseEntity<ApiMessage> deleteAccount(@RequestParam("email") String email) {
        if (!userProfileService.deleteAccount(email)) {
            throw new EntityNotFoundException("Account not found for email: " + email);
        }
        return ResponseEntity.ok(new ApiMessage("Account deleted successfully."));
    }
}
