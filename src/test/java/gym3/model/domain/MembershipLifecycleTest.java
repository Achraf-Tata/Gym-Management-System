package gym3.model.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class MembershipLifecycleTest {
    private static final LocalDate START = LocalDate.of(2026, 1, 1);
    private static final LocalDate END = LocalDate.of(2026, 2, 1);

    @Test
    void paidMembershipFollowsTheScheduleAndAllowsCheckInThroughTheEndDate() {
        Member member = member("Paid");
        assertThat(member.membershipStateOn(START.minusDays(1))).isEqualTo(MembershipLifecycle.NOT_STARTED);
        assertThat(member.membershipStateOn(END.minusDays(8))).isEqualTo(MembershipLifecycle.ACTIVE);
        assertThat(member.membershipStateOn(END.minusDays(7))).isEqualTo(MembershipLifecycle.DUE_SOON);
        assertThat(member.membershipStateOn(END).checkIn()).isTrue();
        assertThat(member.membershipStateOn(END.plusDays(1))).isEqualTo(MembershipLifecycle.EXPIRED);
        assertThat(member.membershipStateOn(END.plusDays(1)).checkIn()).isFalse();
        assertThat(member.status()).isEqualTo("Paid");
    }

    @Test
    void unpaidAndSuspendedMembersCannotCheckIn() {
        assertThat(member("Due").membershipStateOn(START).checkIn()).isFalse();
        MembershipState suspended = member("Paid").membershipStateOn(START).suspend();
        assertThat(suspended).isEqualTo(member("Suspended").membershipStateOn(START));
        assertThat(suspended.checkIn()).isFalse();
        assertThat(suspended.renew()).isSameAs(suspended);
        assertThat(member("Paid").membershipStateOn(END.plusDays(1)).renew())
                .isEqualTo(MembershipLifecycle.PENDING_PAYMENT);
    }

    private Member member(String status) {
        return Member.builder().memberId("M-1").name("Taylor").status(status)
                .startDate(START).endDate(END).build();
    }
}
