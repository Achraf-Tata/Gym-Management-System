package gym3.model.domain;

import java.util.Objects;

public final class Coach extends GymAccount {
    private final String address;
    private final String status;
    private final String picture;

    public Coach(String coachId, String name, String address, String gender, String phone,
                 String status, String picture) {
        super(coachId, name, null, phone, gender);
        this.address = address;
        this.status = status;
        this.picture = picture;
    }

    public String coachId() {
        return accountId();
    }

    public String address() {
        return address;
    }

    public String status() {
        return status;
    }

    public String picture() {
        return picture;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Coach coach)) {
            return false;
        }
        return Objects.equals(coachId(), coach.coachId())
                && Objects.equals(name(), coach.name())
                && Objects.equals(address, coach.address)
                && Objects.equals(gender(), coach.gender())
                && Objects.equals(phone(), coach.phone())
                && Objects.equals(status, coach.status)
                && Objects.equals(picture, coach.picture);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coachId(), name(), address, gender(), phone(), status, picture);
    }
}
