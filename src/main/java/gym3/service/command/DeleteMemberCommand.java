package gym3.service.command;

import gym3.exception.ValidationException;
import gym3.model.domain.Member;
import gym3.repository.MemberRepository;

public final class DeleteMemberCommand implements Command {
    private final MemberRepository members;
    private final String memberId;
    private Member deleted;

    public DeleteMemberCommand(MemberRepository members, String memberId) {
        this.members = members;
        this.memberId = memberId;
    }

    @Override
    public void execute() {
        deleted = members.findByMemberId(memberId)
                .orElseThrow(() -> new ValidationException("The selected member no longer exists."));
        if (!members.deleteByMemberId(memberId)) {
            throw new ValidationException("The selected member could not be deleted.");
        }
    }

    @Override
    public void undo() {
        if (deleted == null || !members.restore(deleted)) {
            throw new ValidationException("The deleted member could not be restored.");
        }
    }
}
