package gym3.model.domain;

import java.util.Objects;

public final class Admin extends GymAccount implements Authenticatable, Notifiable {
    public Admin(String username, String email) {
        super(email, username, email, null, null);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Admin admin
                && Objects.equals(name(), admin.name())
                && Objects.equals(email(), admin.email());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name(), email());
    }
}
