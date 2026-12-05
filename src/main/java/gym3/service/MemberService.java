package gym3.service;

import gym3.config.ServiceFactory;
import gym3.exception.ValidationException;
import gym3.model.IncomeSummary;
import gym3.model.domain.Member;
import gym3.model.domain.MemberStatus;
import gym3.model.plan.*;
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

    public static final double TRAINER_SESSION_FEE = 300.0;
    public static final double LOCKER_FEE = 100.0;
    public static final double NUTRITION_PLAN_FEE = 200.0;

    public record MembershipAddOns(
            boolean personalTrainer,
            boolean locker,
            boolean nutritionPlan,
            boolean promoBundle) {
        public static final MembershipAddOns NONE = new MembershipAddOns(false, false, false, false);
    }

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
        return addMember(email, memberId, name, address, phone, gender, schedule,
                startDate, endDate, status, picture, MembershipAddOns.NONE);
    }

    public boolean addMember(String email, String memberId, String name, String address,
                             String phone, String gender, String schedule, LocalDate startDate,
                             LocalDate endDate, String status, String picture, MembershipAddOns addOns) {
        var form = new MemberValidator.Form(email, memberId, name, address, phone,
                gender, schedule, startDate, endDate, status);
        double price = memberValidator.registrationPrice(form, memberRepository::existsByEmail,
                () -> calculateMembershipPrice(startDate, endDate, addOns));
        return memberRepository.save(buildMember(form, price, picture));
    }

    public boolean updateMember(String email, String memberId, String name, String address,
                                String phone, String gender, String schedule, LocalDate startDate,
                                LocalDate endDate, String status, String picture) {
        return updateMember(email, memberId, name, address, phone, gender, schedule,
                startDate, endDate, status, picture, MembershipAddOns.NONE);
    }

    public boolean updateMember(String email, String memberId, String name, String address,
                                String phone, String gender, String schedule, LocalDate startDate,
                                LocalDate endDate, String status, String picture, MembershipAddOns addOns) {
        Member member = buildValidatedMember(email, memberId, name, address, phone,
                gender, schedule, startDate, endDate, status, picture, addOns);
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
        return addMemberCommand(email, memberId, name, address, phone, gender, schedule,
                startDate, endDate, status, picture, MembershipAddOns.NONE);
    }

    public Command addMemberCommand(String email, String memberId, String name, String address,
                                    String phone, String gender, String schedule, LocalDate startDate,
                                    LocalDate endDate, String status, String picture, MembershipAddOns addOns) {
        return new AddMemberCommand(memberRepository, memberId, () -> addMember(
                email, memberId, name, address, phone, gender, schedule, startDate, endDate, status, picture, addOns));
    }

    public Command updateMemberCommand(String email, String memberId, String name, String address,
                                       String phone, String gender, String schedule, LocalDate startDate,
                                       LocalDate endDate, String status, String picture) {
        return updateMemberCommand(email, memberId, name, address, phone, gender, schedule,
                startDate, endDate, status, picture, MembershipAddOns.NONE);
    }

    public Command updateMemberCommand(String email, String memberId, String name, String address,
                                       String phone, String gender, String schedule, LocalDate startDate,
                                       LocalDate endDate, String status, String picture, MembershipAddOns addOns) {
        return new UpdateMemberCommand(memberRepository, memberId, () -> updateMember(
                email, memberId, name, address, phone, gender, schedule, startDate, endDate, status, picture, addOns));
    }

    public Command deleteMemberCommand(String memberId) {
        return new DeleteMemberCommand(memberRepository, memberId);
    }

    public double calculateMembershipPrice(LocalDate startDate, LocalDate endDate) {
        return calculateMembershipPrice(startDate, endDate, MembershipAddOns.NONE);
    }

    public double calculateMembershipPrice(LocalDate startDate, LocalDate endDate, MembershipAddOns addOns) {
        if (startDate == null || endDate == null) {
            throw new ValidationException("Start and end dates are required.");
        }
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        MembershipPlan plan = buildPlan(days, addOns);
        double dailyRate = plan.getPrice() / plan.getDurationDays();
        double cents = days * dailyRate * 100.0;
        if (!Double.isFinite(cents) || cents >= Long.MAX_VALUE) {
            throw new ValidationException("Membership price is too large to calculate.");
        }
        return Math.round(cents) / 100.0;
    }

    public MembershipPlan buildPlan(long days, MembershipAddOns addOns) {
        MembershipPlan plan = planRegistry.selectPlanForDuration(days);
        MembershipAddOns selected = addOns != null ? addOns : MembershipAddOns.NONE;
        if (selected.promoBundle()) {
            MembershipPlan promo = planRegistry.createPlan(PlanRegistry.PROMO_MONTHLY_PLAN);
            plan = new PlanBundle("Membership Bundle", List.of(plan, promo));
        }
        if (selected.personalTrainer()) {
            plan = new TrainerSessionDecorator(plan, TRAINER_SESSION_FEE);
        }
        if (selected.locker()) {
            plan = new LockerDecorator(plan, LOCKER_FEE);
        }
        if (selected.nutritionPlan()) {
            plan = new NutritionPlanDecorator(plan, NUTRITION_PLAN_FEE);
        }
        return plan;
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
                                            String picture, MembershipAddOns addOns) {
        ValidationResult validation = memberValidator.validate(email, memberId, name, address, phone,
                gender, schedule, startDate, endDate, status);
        if (!validation.isValid()) {
            throw new ValidationException(validation.getErrorMessage());
        }
        var form = new MemberValidator.Form(email, memberId, name, address, phone,
                gender, schedule, startDate, endDate, status);
        return buildMember(form, calculateMembershipPrice(startDate, endDate, addOns), picture);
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
