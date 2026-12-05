package gym3.api.dto;

import gym3.model.domain.Coach;

public record CoachResponse(
        String coachId,
        String name,
        String address,
        String gender,
        String phone,
        String status,
        String picture) {

    public static CoachResponse from(Coach coach) {
        return new CoachResponse(
                coach.coachId(),
                coach.name(),
                coach.address(),
                coach.gender(),
                coach.phone(),
                coach.status(),
                coach.picture()
        );
    }
}
