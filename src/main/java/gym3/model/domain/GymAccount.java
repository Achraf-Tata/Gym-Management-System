package gym3.model.domain;

import java.util.Objects;

/**
 * Shared identity for members, coaches, and dashboard admins.
 * The account ID and display name are always present. Email, phone, and gender
 * may be {@code null} when absent from the profile.
 */
public abstract class GymAccount {
    private final String accountId;
    private final String name;
    private final String email;
    private final String phone;
    private final String gender;

    /** @throws NullPointerException if the account ID or name is null */
    protected GymAccount(String accountId, String name, String email, String phone, String gender) {
        this.accountId = Objects.requireNonNull(accountId, "accountId");
        this.name = Objects.requireNonNull(name, "name");
        this.email = email;
        this.phone = phone;
        this.gender = gender;
    }

    public final String accountId() {
        return accountId;
    }

    public final String name() {
        return name;
    }

    public final String getDisplayName() {
        return name;
    }

    public final String email() {
        return email;
    }

    public final String phone() {
        return phone;
    }

    public final String gender() {
        return gender;
    }
}
