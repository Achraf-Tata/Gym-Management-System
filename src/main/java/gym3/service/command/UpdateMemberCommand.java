package gym3.service.command;

import gym3.exception.ValidationException;
import gym3.model.domain.Member;
import gym3.repository.MemberRepository;

import java.util.function.BooleanSupplier;

/** Also covers renewals, which are saved as an update to a member's subscription dates. */
public final class UpdateMemberCommand implements Command {
    private final MemberRepository members;
    private final String memberId;
    private final BooleanSupplier update;
    private Member previous;
    private Member saved;

    public UpdateMemberCommand(MemberRepository members, String memberId, BooleanSupplier update) {
        this.members = members;
        this.memberId = memberId;
        this.update = update;
    }

    @Override
    public void execute() {
        previous = members.findByMemberId(memberId)
                .orElseThrow(() -> new ValidationException("The selected member no longer exists."));
        if (!update.getAsBoolean()) {
            throw new ValidationException("The selected member could not be updated.");
        }
        saved = members.findByMemberId(memberId).orElseThrow();
    }

    @Override
    public void undo() {
        if (saved == null || members.findByMemberId(memberId).filter(saved::equals).isEmpty()
                || !members.update(previous)) {
            throw new ValidationException("The member has changed and the update could not be undone.");
        }
    }
}
