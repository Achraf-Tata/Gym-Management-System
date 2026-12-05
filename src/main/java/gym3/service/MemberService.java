package gym3.service;

import gym3.config.ServiceFactory;
import gym3.exception.ValidationException;
import gym3.model.IncomeSummary;
import gym3.model.domain.Member;
import gym3.model.domain.MemberStatus;
import gym3.model.plan.MembershipPlan;
import gym3.model.plan.PlanRegistry;
import gym3.repository.MemberRepository;
import gym3.service.command.AddMemberCommand;
import gym3.service.command.Command;
import gym3.service.command.DeleteMemberCommand;
import gym3.service.command.UpdateMemberCommand;
import gym3.validator.MemberValidator;
import gym3.validator.ValidationResult;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

public class MemberService {

    private final MemberRepository memberRepository;
    private final MemberValidator memberValidator;
    private final PlanRegistry planRegistry;

    public MemberService() {
        this(ServiceFactory.repositories().memberRepository(), new MemberValidator(), new PlanRegistry());
    }

    public MemberService(MemberRepository memberRepository, MemberValidator memberValidator,
                         PlanRegistry planRegistry) {
        if (memberRepository == null || memberValidator == null || planRegistry == null) {
            throw new ValidationException("MemberService dependencies cannot be null");
        }
        this.memberRepository = memberRepository;
        this.memberValidator = memberValidator;
        this.planRegistry = planRegistry;
    }

    public List<Member> findAll() {
        return memberRepository.findAll();
    }

    public boolean matchesMemberSearch(Member member, String query) {
        return matchesPaymentSearch(member, query)
                || SearchText.contains(query, member.address(), member.phone(), member.gender(), member.schedule());
    }

    public boolean matchesPaymentSearch(Member member, String query) {
        return SearchText.contains(query, member.email(), member.memberId(), Objects.toString(member.id(), null),
                member.name(), Objects.toString(member.startDate(), null),
                Objects.toString(member.endDate(), null), member.status());
    }

    public boolean addMember(String email, String memberId, String name, String address,
                             String phone, String gender, String schedule, LocalDate startDate,
                             LocalDate endDate, String status, String picture) {
        var form = new MemberValidator.Form(email, memberId, name, address, phone,
                gender, schedule, startDate, endDate, status);
        double price = memberValidator.registrationPrice(form, memberRepository::existsByEmail,
                () -> calculateMembershipPrice(startDate, endDate));
        return memberRepository.save(buildMember(form, price, picture));
    }

    public boolean updateMember(String email, String memberId, String name, String address,
                                String phone, String gender, String schedule, LocalDate startDate,
                                LocalDate endDate, String status, String picture) {
        Member member = buildValidatedMember(email, memberId, name, address, phone,
                gender, schedule, startDate, endDate, status, picture);
        return memberRepository.update(member);
    }

    public boolean deleteMember(String memberId) {
        if (memberId == null || memberId.trim().isEmpty()) {
            throw new ValidationException("Please select a member to delete.");
        }
        return memberRepository.deleteByMemberId(memberId);
    }

    public Command addMemberCommand(String email, String memberId, String name, String address,
                                    String phone, String gender, String schedule, LocalDate startDate,
                                    LocalDate endDate, String status, String picture) {
        return new AddMemberCommand(memberRepository, memberId, () -> addMember(
                email, memberId, name, address, phone, gender, schedule, startDate, endDate, status, picture));
    }

    public Command updateMemberCommand(String email, String memberId, String name, String address,
                                       String phone, String gender, String schedule, LocalDate startDate,
                                       LocalDate endDate, String status, String picture) {
        return new UpdateMemberCommand(memberRepository, memberId, () -> updateMember(
                email, memberId, name, address, phone, gender, schedule, startDate, endDate, status, picture));
    }

    public Command deleteMemberCommand(String memberId) {
        return new DeleteMemberCommand(memberRepository, memberId);
    }

    public double calculateMembershipPrice(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new ValidationException("Start and end dates are required.");
        }
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        MembershipPlan plan = planRegistry.selectPlanForDuration(days);
        double dailyRate = plan.getPrice() / plan.getDurationDays();
        double cents = days * dailyRate * 100.0;
        if (!Double.isFinite(cents) || cents >= Long.MAX_VALUE) {
            throw new ValidationException("Membership price is too large to calculate.");
        }
        return Math.round(cents) / 100.0;
    }

    public int countPaidMembers() {
        return memberRepository.countPaidMembers();
    }

    public double sumPaidRevenue() {
        return memberRepository.sumPaidMemberPrices();
    }

    public List<IncomeSummary> getIncomeByStartDate(int limit) {
        return memberRepository.findIncomeByStartDate(limit);
    }

    public List<String> findDueMemberIds() {
        return memberRepository.findMemberIdsByStatus(MemberStatus.DUE.toDbValue());
    }

    public String findNameByMemberId(String memberId) {
        return memberRepository.findNameByMemberId(memberId);
    }

    public Double findPriceByNameAndMemberId(String name, String memberId) {
        return memberRepository.findPriceByNameAndMemberId(name, memberId);
    }

    private Member buildValidatedMember(String email, String memberId, String name, String address,
                                            String phone, String gender, String schedule,
                                            LocalDate startDate, LocalDate endDate, String status,
                                            String picture) {
        ValidationResult validation = memberValidator.validate(email, memberId, name, address, phone,
                gender, schedule, startDate, endDate, status);
        if (!validation.isValid()) {
            throw new ValidationException(validation.getErrorMessage());
        }
        var form = new MemberValidator.Form(email, memberId, name, address, phone,
                gender, schedule, startDate, endDate, status);
        return buildMember(form, calculateMembershipPrice(startDate, endDate), picture);
    }

    private Member buildMember(MemberValidator.Form form, double calculatedPrice, String picture) {
        return Member.builder()
                .memberId(form.memberId())
                .name(form.name())
                .databaseId(0)
                .email(form.email())
                .address(form.address())
                .phone(form.phone())
                .gender(form.gender())
                .schedule(form.schedule())
                .startDate(form.startDate())
                .endDate(form.endDate())
                .price(String.valueOf(calculatedPrice))
                .status(form.status())
                .picture(picture != null ? picture : "")
                .build();
    }
}
