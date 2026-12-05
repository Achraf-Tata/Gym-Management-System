package gym3.viewmodel;

import gym3.model.domain.Member;
import gym3.model.domain.MemberSnapshot;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

public final class DraftCaretaker {
    private final Deque<MemberSnapshot> snapshots = new ArrayDeque<>();

    public void remember(Member member) {
        snapshots.push(member.createSnapshot());
    }

    public Optional<Member> restore() {
        return Optional.ofNullable(snapshots.poll()).map(Member::restore);
    }

    public void clear() {
        snapshots.clear();
    }
}
