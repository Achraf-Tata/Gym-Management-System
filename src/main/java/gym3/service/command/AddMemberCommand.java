package gym3.service.command;

import gym3.exception.ValidationException;
import gym3.model.domain.Member;
import gym3.repository.MemberRepository;

import java.util.function.BooleanSupplier;

public final class AddMemberCommand implements Command {
    private final MemberRepository members;
    private final String memberId;
    private final BooleanSupplier add;
    private Member saved;

    public AddMemberCommand(MemberRepository members, String memberId, BooleanSupplier add) {
        this.members = members;
        this.memberId = memberId;
        this.add = add;
    }

    @Override
    public void execute() {
        if (!add.getAsBoolean()) {
            throw new ValidationException("The member could not be added.");
        }
        saved = members.findByMemberId(memberId).orElseThrow();
    }

    @Override
    public void undo() {
        if (saved == null || members.findByMemberId(memberId).filter(saved::equals).isEmpty()
                || !members.deleteByMemberId(memberId)) {
            throw new ValidationException("The added member has changed and could not be removed.");
        }
    }
}
