package gym3.model.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduleFlyweightTest {
    @Test
    void membersShareSlotMetadataButKeepTheirOwnMembershipDates() {
        Member first = Member.builder().memberId("M-1").name("Taylor").schedule("8am - 10am")
                .startDate(LocalDate.of(2026, 1, 1)).status("Paid").build();
        Member second = Member.builder().memberId("M-2").name("Jordan").schedule(new String("8am - 10am"))
                .startDate(LocalDate.of(2026, 2, 1)).status("Due").build();
        ScheduleFlyweight slot = first.scheduleSlot().orElseThrow();

        assertThat(second.scheduleSlot().orElseThrow()).isSameAs(slot);
        assertThat(ScheduleFlyweightFactory.get(Schedule.EIGHT_TO_TEN_AM)).isSameAs(slot);
        assertThat(ScheduleFlyweightFactory.get(Schedule.TEN_AM_TO_NOON)).isNotSameAs(slot);
        assertThat(slot.startsAt()).isEqualTo(LocalTime.of(8, 0));
        assertThat(slot.endsAt()).isEqualTo(LocalTime.of(10, 0));
        assertThat(second.schedule()).isEqualTo("8am - 10am");
        assertThat(second.startDate()).isNotEqualTo(first.startDate());
        assertThat(second.status()).isNotEqualTo(first.status());
    }

    @Test
    void preservesLegacyAndMissingLabelsWithoutCreatingSlots() {
        Member.Builder builder = Member.builder().memberId("M-1").name("Taylor");
        Member legacy = builder.schedule("Morning").build();
        Member missing = builder.schedule(null).build();

        assertThat(legacy.schedule()).isEqualTo("Morning");
        assertThat(legacy.scheduleSlot()).isEmpty();
        assertThat(missing.schedule()).isNull();
        assertThat(missing.scheduleSlot()).isEmpty();
    }
}
