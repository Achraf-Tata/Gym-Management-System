package gym3.model.domain;

/** Shared identity for members, coaches, and dashboard admins. Profile details may be absent. */
public abstract class GymAccount {
    private final String accountId;
    private final String name;
    private final String email;
    private final String phone;
    private final String gender;

    protected GymAccount(String accountId, String name, String email, String phone, String gender) {
        this.accountId = accountId;
        this.name = name;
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
