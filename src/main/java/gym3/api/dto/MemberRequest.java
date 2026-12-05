package gym3.api.dto;

import gym3.service.MemberService;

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
        String picture,
        Boolean personalTrainer,
        Boolean locker,
        Boolean nutritionPlan,
        Boolean promoBundle) {

    public MemberRequest(String email, String memberId, String name, String address, String phone,
                         String gender, String schedule, LocalDate startDate, LocalDate endDate,
                         String status, String picture) {
        this(email, memberId, name, address, phone, gender, schedule, startDate, endDate, status,
                picture, false, false, false, false);
    }

    public MemberService.MembershipAddOns toAddOns() {
        return new MemberService.MembershipAddOns(
                Boolean.TRUE.equals(personalTrainer),
                Boolean.TRUE.equals(locker),
                Boolean.TRUE.equals(nutritionPlan),
                Boolean.TRUE.equals(promoBundle)
        );
    }
}
