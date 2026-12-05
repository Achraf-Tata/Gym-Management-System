package gym3.service.command;

import gym3.exception.ValidationException;
import gym3.model.domain.Coach;
import gym3.repository.CoachRepository;

public final class DeleteCoachCommand implements Command {
    private final CoachRepository coaches;
    private final String coachId;
    private Coach deleted;

    public DeleteCoachCommand(CoachRepository coaches, String coachId) {
        this.coaches = coaches;
        this.coachId = coachId;
    }

    @Override
    public void execute() {
        deleted = coaches.findById(coachId)
                .orElseThrow(() -> new ValidationException("The selected coach no longer exists."));
        if (!coaches.deleteById(coachId)) {
            throw new ValidationException("The selected coach could not be deleted.");
        }
    }

    @Override
    public void undo() {
        if (deleted == null || !coaches.save(deleted)) {
            throw new ValidationException("The deleted coach could not be restored.");
        }
    }
}
