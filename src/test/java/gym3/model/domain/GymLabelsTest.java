package gym3.model.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GymLabelsTest {
    @Test
    void mapsEnumChoicesToTheirStoredLabels() {
        assertThat(MemberStatus.PAID.toDbValue()).isEqualTo("Paid");
        assertThat(MemberStatus.fromDbValue("Due")).contains(MemberStatus.DUE);
        assertThat(CoachStatus.ACTIVE.toDbValue()).isEqualTo("Active");
        assertThat(CoachStatus.fromDbValue("Inactive")).contains(CoachStatus.INACTIVE);
        assertThat(Schedule.EIGHT_TO_TEN_AM.toDbValue()).isEqualTo("8am - 10am");
        assertThat(Schedule.fromDbValue("8pm - 10pm")).contains(Schedule.EIGHT_TO_TEN_PM);
        assertThat(Schedule.fromDbValue("Morning")).isEmpty();
        assertThat(MemberStatus.fromDbValue(null)).isEmpty();
    }
}
