package gym3.model.domain;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class Member extends GymAccount implements Notifiable, Payable, Exportable {
    private final Integer id;
    private final String address;
    private final ScheduleFlyweight scheduleSlot;
    private final String legacySchedule;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final String price;
    private final String status;
    private final MembershipState membershipState;
    private final String picture;

    private Member(Builder builder) {
        super(builder.memberId, builder.name, builder.email, builder.phone, builder.gender);
        this.id = builder.databaseId;
        this.address = builder.address;
        this.scheduleSlot = ScheduleFlyweightFactory.find(builder.schedule).orElse(null);
        this.legacySchedule = scheduleSlot == null ? builder.schedule : null;
        this.startDate = builder.startDate;
        this.endDate = builder.endDate;
        this.price = builder.price;
        this.status = builder.status;
        this.membershipState = MembershipLifecycle.fromStatus(status);
        this.picture = builder.picture;
    }

    public Integer id() {
        return id;
    }

    public String memberId() {
        return accountId();
    }

    public String address() {
        return address;
    }

    public String schedule() {
        return scheduleSlot == null ? legacySchedule : scheduleSlot.label();
    }

    public Optional<ScheduleFlyweight> scheduleSlot() {
        return Optional.ofNullable(scheduleSlot);
    }

    public LocalDate startDate() {
        return startDate;
    }

    public LocalDate endDate() {
        return endDate;
    }

    public String price() {
        return price;
    }

    /** Returns the stored price as an amount, or null when it is missing or unreadable. */
    public Double priceAmount() {
        if (price == null || price.isBlank()) {
            return null;
        }
        try {
            double amount = Double.parseDouble(price);
            return Double.isFinite(amount) ? amount : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String status() {
        return status;
    }

    public MembershipState membershipStateOn(LocalDate date) {
        return membershipState.onDate(this, Objects.requireNonNull(date, "date"));
    }

    public String picture() {
        return picture;
    }

    public MemberSnapshot createSnapshot() {
        return new MemberSnapshot(this);
    }

    public static Member restore(MemberSnapshot snapshot) {
        return snapshot.restore();
    }

    @Override
    public Map<String, String> toExportRow() {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("Member ID", memberId());
        row.put("Name", name());
        row.put("Email", Objects.toString(email(), ""));
        row.put("Phone", Objects.toString(phone(), ""));
        row.put("Gender", Objects.toString(gender(), ""));
        row.put("Address", Objects.toString(address, ""));
        row.put("Schedule", Objects.toString(schedule(), ""));
        row.put("Start Date", Objects.toString(startDate, ""));
        row.put("End Date", Objects.toString(endDate, ""));
        row.put("Price", Objects.toString(price, ""));
        row.put("Status", Objects.toString(status, ""));
        return Collections.unmodifiableMap(row);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Member member)) {
            return false;
        }
        return Objects.equals(email(), member.email())
                && Objects.equals(id, member.id)
                && Objects.equals(memberId(), member.memberId())
                && Objects.equals(name(), member.name())
                && Objects.equals(address, member.address)
                && Objects.equals(phone(), member.phone())
                && Objects.equals(gender(), member.gender())
                && Objects.equals(schedule(), member.schedule())
                && Objects.equals(startDate, member.startDate)
                && Objects.equals(endDate, member.endDate)
                && Objects.equals(price, member.price)
                && Objects.equals(status, member.status)
                && Objects.equals(picture, member.picture);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email(), id, memberId(), name(), address, phone(), gender(),
                schedule(), startDate, endDate, price, status, picture);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String memberId;
        private String name;
        private String email;
        private Integer databaseId;
        private String address;
        private String phone;
        private String gender;
        private String schedule;
        private LocalDate startDate;
        private LocalDate endDate;
        private String price;
        private String status;
        private String picture;

        private Builder() {
        }

        public Builder memberId(String memberId) {
            this.memberId = memberId;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder databaseId(Integer databaseId) {
            this.databaseId = databaseId;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder gender(String gender) {
            this.gender = gender;
            return this;
        }

        public Builder schedule(String schedule) {
            this.schedule = schedule;
            return this;
        }

        public Builder startDate(LocalDate startDate) {
            this.startDate = startDate;
            return this;
        }

        public Builder endDate(LocalDate endDate) {
            this.endDate = endDate;
            return this;
        }

        public Builder price(String price) {
            this.price = price;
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

        public Member build() {
            return new Member(this);
        }
    }
}
