package gym3.model.domain;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class Coach extends GymAccount implements Notifiable, Exportable {
    private final String address;
    private final String status;
    private final String picture;

    private Coach(Builder builder) {
        super(builder.coachId, builder.name, null, builder.phone, builder.gender);
        this.address = builder.address;
        this.status = builder.status;
        this.picture = builder.picture;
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
    public Map<String, String> toExportRow() {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("Coach ID", coachId());
        row.put("Name", name());
        row.put("Address", Objects.toString(address, ""));
        row.put("Gender", Objects.toString(gender(), ""));
        row.put("Phone", Objects.toString(phone(), ""));
        row.put("Status", Objects.toString(status, ""));
        return Collections.unmodifiableMap(row);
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

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String coachId;
        private String name;
        private String address;
        private String gender;
        private String phone;
        private String status;
        private String picture;

        private Builder() {
        }

        public Builder coachId(String coachId) {
            this.coachId = coachId;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder gender(String gender) {
            this.gender = gender;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public Builder picture(String picture) {
            this.picture = picture;
            return this;
        }

        public Coach build() {
            return new Coach(this);
        }
    }
}
