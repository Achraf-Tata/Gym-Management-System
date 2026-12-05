package gym3.api.dto;

import gym3.model.domain.Admin;

public record ProfileResponse(String username, String email, String displayName) {

    public static ProfileResponse from(Admin admin) {
        return new ProfileResponse(admin.name(), admin.email(), admin.getDisplayName());
    }
}
