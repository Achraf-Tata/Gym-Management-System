package gym3.repository;

import gym3.exception.ValidationException;
import gym3.model.domain.Coach;
import gym3.model.domain.Member;
import gym3.service.command.AddMemberCommand;
import gym3.service.command.CommandHistory;
import gym3.service.command.DeleteCoachCommand;
import gym3.service.command.DeleteMemberCommand;
import gym3.service.command.UpdateMemberCommand;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommandRepositoryTest {
    @Test
    void reversesMemberWritesInOrderAndRestoresTheOriginalDatabaseId() throws Exception {
        try (var database = new RepositoryTestDatabase()) {
            MemberRepository members = new JdbcMemberRepository(database.jdbcHelper());
            var history = new CommandHistory();
            history.execute(new AddMemberCommand(members, "M-1", () -> members.save(member(1))));
            Member original = members.findByMemberId("M-1").orElseThrow();
            history.execute(new UpdateMemberCommand(members, "M-1", () -> members.update(member(2))));
            Member renewed = members.findByMemberId("M-1").orElseThrow();
            history.execute(new DeleteMemberCommand(members, "M-1"));

            assertThat(members.findByMemberId("M-1")).isEmpty();
            history.undo();
            assertThat(members.findByMemberId("M-1")).contains(renewed);
            history.undo();
            assertThat(members.findByMemberId("M-1")).contains(original);
            history.undo();
            assertThat(members.findByMemberId("M-1")).isEmpty();
            assertThat(history.canUndo()).isFalse();
        }
    }

    @Test
    void restoresACoachAndLeavesFailedUndoInHistory() throws Exception {
        try (var database = new RepositoryTestDatabase()) {
            var coaches = new CoachRepository(database.jdbcHelper());
            var coach = Coach.builder().coachId("C-1").name("Taylor").picture("").build();
            coaches.save(coach);
            var history = new CommandHistory();
            history.execute(new DeleteCoachCommand(coaches, "C-1"));
            history.undo();
            assertThat(coaches.findById("C-1")).contains(coach);
        }

        MemberRepository members = new InMemoryMemberRepository();
        var history = new CommandHistory();
        assertThatThrownBy(() -> history.execute(new DeleteMemberCommand(members, "missing")))
                .isInstanceOf(ValidationException.class);
        assertThat(history.canUndo()).isFalse();
        history.execute(new AddMemberCommand(members, "M-1", () -> members.save(member(1))));
        members.update(member(2));
        assertThatThrownBy(history::undo).isInstanceOf(ValidationException.class);
        assertThat(history.canUndo()).isTrue();
        assertThat(members.findByMemberId("M-1")).get().extracting(Member::endDate)
                .isEqualTo(LocalDate.of(2026, 3, 2));
    }

    private Member member(int endDay) {
        return Member.builder().memberId("M-1").name("Morgan").startDate(LocalDate.of(2026, 2, 1))
                .endDate(LocalDate.of(2026, 3, endDay)).build();
    }
}
