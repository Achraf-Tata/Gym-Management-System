package gym3.api.dto;

import gym3.model.domain.Member;

import java.time.LocalDate;

public record MemberResponse(
        Integer id,
        String memberId,
        String name,
        String email,
        String address,
        String phone,
        String gender,
        String schedule,
        LocalDate startDate,
        LocalDate endDate,
        String price,
        String status,
        String membershipState,
        String picture) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(
                member.id(),
                member.memberId(),
                member.name(),
                member.email(),
                member.address(),
                member.phone(),
                member.gender(),
                member.schedule(),
                member.startDate(),
                member.endDate(),
                member.price(),
                member.status(),
                member.membershipStateOn(LocalDate.now()).label(),
                member.picture()
        );
    }
}
