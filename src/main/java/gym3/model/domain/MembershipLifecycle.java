package gym3.model.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public enum MembershipLifecycle implements MembershipState {
    PENDING_PAYMENT("Pending payment"),
    NOT_STARTED("Not started"),
    ACTIVE("Active") {
        @Override
        public boolean checkIn() {
            return true;
        }

        @Override
        public MembershipState onDate(Member member, LocalDate date) {
            if (member.startDate() != null && date.isBefore(member.startDate())) {
                return NOT_STARTED;
            }
            if (member.endDate() == null) {
                return this;
            }
            long daysRemaining = ChronoUnit.DAYS.between(date, member.endDate());
            if (daysRemaining < 0) {
                return EXPIRED;
            }
            return daysRemaining <= 7 ? DUE_SOON : this;
        }
    },
    DUE_SOON("Due soon") {
        @Override
        public boolean checkIn() {
            return true;
        }
    },
    EXPIRED("Expired"),
    SUSPENDED("Suspended") {
        @Override
        public MembershipState renew() {
            return this;
        }
    };

    private final String label;

    MembershipLifecycle(String label) {
        this.label = label;
    }

    static MembershipLifecycle fromStatus(String status) {
        return MemberStatus.fromDbValue(status).map(value -> switch (value) {
            case PAID -> ACTIVE;
            case DUE -> PENDING_PAYMENT;
            case SUSPENDED -> SUSPENDED;
        }).orElse(PENDING_PAYMENT);
    }

    @Override
    public String label() {
        return label;
    }

    @Override
    public boolean checkIn() {
        return false;
    }

    @Override
    public MembershipState onDate(Member member, LocalDate date) {
        return this;
    }

    @Override
    public MembershipState renew() {
        return PENDING_PAYMENT;
    }

    @Override
    public MembershipState suspend() {
        return SUSPENDED;
    }
}
