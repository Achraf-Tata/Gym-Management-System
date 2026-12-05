package gym3.model.domain;

import gym3.viewmodel.DraftCaretaker;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class MemberSnapshotTest {
    @Test
    void restoresTheWholeMemberInReverseSnapshotOrder() {
        Member saved = Member.builder().memberId("M-1").databaseId(8).name("Taylor").email("t@example.com")
                .address("North").phone("0123456789").gender("Others").schedule("8am - 10am").status("Paid")
                .startDate(LocalDate.of(2026, 1, 1)).endDate(LocalDate.of(2026, 2, 1))
                .price("150").picture("saved.png").build();
        Member edited = Member.builder().memberId("M-1").name("Edited").picture("draft.png").build();
        var caretaker = new DraftCaretaker();
        caretaker.remember(saved);
        caretaker.remember(edited);

        assertThat(caretaker.restore()).contains(edited);
        assertThat(caretaker.restore()).contains(saved);
        assertThat(caretaker.restore()).isEmpty();

        caretaker.remember(saved);
        caretaker.clear();
        assertThat(caretaker.restore()).isEmpty();
    }
}
