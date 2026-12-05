package gym3.model.domain;

import java.time.LocalDate;

public interface MembershipState {
    String label();

    boolean checkIn();

    MembershipState onDate(Member member, LocalDate date);

    MembershipState renew();

    MembershipState suspend();
}
