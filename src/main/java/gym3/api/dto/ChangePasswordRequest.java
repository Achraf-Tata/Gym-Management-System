package gym3.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(
        @NotBlank String email,
        @NotBlank String currentPassword,
        @NotBlank String newPassword) {
}
