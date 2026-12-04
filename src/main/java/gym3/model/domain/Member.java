package gym3.model.domain;

public record Member(
        String email,
        Integer id,
        String memberId,
        String name,
        String address,
        String phone,
        String gender,
        String schedule,
        String startDate,
        String endDate,
        String price,
        String status,
        String picture
) {
}
