package gym3.api.dto;

import java.time.LocalDate;

public record MemberRequest(
        String email,
        String memberId,
        String name,
        String address,
        String phone,
        String gender,
        String schedule,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        String picture) {
}
