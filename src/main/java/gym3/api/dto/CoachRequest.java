package gym3.api.dto;

public record CoachRequest(
        String coachId,
        String name,
        String address,
        String gender,
        String phone,
        String status,
        String picture) {
}
