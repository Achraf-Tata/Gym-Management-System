package gym3.model.domain;

/** A snapshot of an immutable member that can be restored by Member. */
public final class MemberSnapshot {
    private final Member member;

    MemberSnapshot(Member member) {
        this.member = member;
    }

    Member restore() {
        return member;
    }
}
