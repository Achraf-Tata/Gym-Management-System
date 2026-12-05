package gym3.api.controller;

import gym3.api.dto.*;
import gym3.exception.EntityNotFoundException;
import gym3.model.domain.Member;
import gym3.service.MemberService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/members")
public class MemberApiController {

    private final MemberService memberService;

    public MemberApiController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public List<MemberResponse> listMembers(@RequestParam(name = "q", required = false) String q) {
        List<Member> members = memberService.findAll();
        if (q != null && !q.isBlank()) {
            members = members.stream()
                    .filter(member -> memberService.matchesMemberSearch(member, q))
                    .toList();
        }
        return members.stream().map(MemberResponse::from).toList();
    }

    @GetMapping("/{memberId}")
    public MemberResponse getMember(@PathVariable("memberId") String memberId) {
        return memberService.findAll().stream()
                .filter(member -> member.memberId().equals(memberId))
                .findFirst()
                .map(MemberResponse::from)
                .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberId));
    }

    @GetMapping("/price")
    public Map<String, Object> calculatePrice(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(name = "personalTrainer", defaultValue = "false") boolean personalTrainer,
            @RequestParam(name = "locker", defaultValue = "false") boolean locker,
            @RequestParam(name = "nutritionPlan", defaultValue = "false") boolean nutritionPlan,
            @RequestParam(name = "promoBundle", defaultValue = "false") boolean promoBundle) {
        MemberService.MembershipAddOns addOns = new MemberService.MembershipAddOns(
                personalTrainer, locker, nutritionPlan, promoBundle);
        double price = memberService.calculateMembershipPrice(startDate, endDate, addOns);
        return Map.of("startDate", startDate, "endDate", endDate, "price", price);
    }

    @PostMapping
    public ResponseEntity<ApiMessage> createMember(@RequestBody MemberRequest request) {
        memberService.addMember(
                request.email(),
                request.memberId(),
                request.name(),
                request.address(),
                request.phone(),
                request.gender(),
                request.schedule(),
                request.startDate(),
                request.endDate(),
                request.status(),
                request.picture(),
                request.toAddOns()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiMessage("Member created successfully."));
    }

    @PutMapping("/{memberId}")
    public ResponseEntity<ApiMessage> updateMember(@PathVariable("memberId") String memberId,
                                                   @RequestBody MemberRequest request) {
        boolean updated = memberService.updateMember(
                request.email(),
                memberId,
                request.name(),
                request.address(),
                request.phone(),
                request.gender(),
                request.schedule(),
                request.startDate(),
                request.endDate(),
                request.status(),
                request.picture(),
                request.toAddOns()
        );
        if (!updated) {
            throw new EntityNotFoundException("Member not found: " + memberId);
        }
        return ResponseEntity.ok(new ApiMessage("Member updated successfully."));
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> deleteMember(@PathVariable("memberId") String memberId) {
        if (!memberService.deleteMember(memberId)) {
            throw new EntityNotFoundException("Member not found: " + memberId);
        }
        return ResponseEntity.noContent().build();
    }
}
