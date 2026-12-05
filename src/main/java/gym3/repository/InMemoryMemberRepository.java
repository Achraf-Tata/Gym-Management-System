package gym3.repository;

import gym3.exception.DatabaseException;
import gym3.exception.ValidationException;
import gym3.model.IncomeSummary;
import gym3.model.domain.Member;
import gym3.model.domain.MemberStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class InMemoryMemberRepository implements MemberRepository {
    private final Map<String, Member> members = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public synchronized List<Member> findAll() {
        return List.copyOf(members.values());
    }

    @Override
    public synchronized Optional<Member> findByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(members.get(memberId));
    }

    @Override
    public synchronized boolean existsByEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        String key = email.trim();
        return members.values().stream().map(Member::email).filter(Objects::nonNull)
                .anyMatch(stored -> stored.trim().equalsIgnoreCase(key));
    }

    @Override
    public synchronized boolean save(Member member) {
        requireMember(member);
        if (members.containsKey(member.memberId())) {
            throw new DatabaseException("Database constraint violation");
        }
        members.put(member.memberId(), storedMember(member, nextId, member.status()));
        nextId++;
        return true;
    }

    @Override
    public synchronized boolean update(Member member) {
        requireMember(member);
        Member stored = members.get(member.memberId());
        if (stored == null) {
            return false;
        }
        members.put(member.memberId(), storedMember(member, stored.id(), member.status()));
        return true;
    }

    @Override
    public synchronized boolean restore(Member member) {
        requireMember(member);
        if (member.id() == null || member.id() <= 0) {
            throw new ValidationException("A stored member ID is required for restoration.");
        }
        if (members.containsKey(member.memberId())
                || members.values().stream().anyMatch(existing -> member.id().equals(existing.id()))) {
            throw new DatabaseException("Database constraint violation");
        }
        members.put(member.memberId(), member);
        nextId = Math.max(nextId, member.id() + 1);
        return true;
    }

    @Override
    public synchronized boolean deleteByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return false;
        }
        return members.remove(memberId) != null;
    }

    @Override
    public synchronized int countPaidMembers() {
        return (int) members.values().stream()
                .filter(InMemoryMemberRepository::isPaid)
                .count();
    }

    @Override
    public synchronized double sumPaidMemberPrices() {
        return members.values().stream()
                .filter(InMemoryMemberRepository::isPaid)
                .mapToDouble(InMemoryMemberRepository::priceOrZero)
                .sum();
    }

    @Override
    public synchronized List<IncomeSummary> findIncomeByStartDate(int limit) {
        if (limit <= 0) {
            throw new ValidationException("Limit must be positive");
        }
        Map<LocalDate, Double> incomeByDate = new TreeMap<>(Comparator.nullsFirst(Comparator.naturalOrder()));
        for (Member member : members.values()) {
            if (isPaid(member)) {
                incomeByDate.merge(member.startDate(), priceOrZero(member), Double::sum);
            }
        }
        List<IncomeSummary> summaries = incomeByDate.entrySet().stream()
                .limit(limit)
                .map(entry -> new IncomeSummary(Objects.toString(entry.getKey(), null), entry.getValue()))
                .collect(Collectors.toCollection(ArrayList::new));
        return Collections.unmodifiableList(summaries);
    }

    @Override
    public synchronized List<String> findMemberIdsByStatus(String status) {
        if (status == null || status.isBlank()) {
            return List.of();
        }
        return members.values().stream()
                .filter(member -> status.equals(member.status()))
                .map(Member::memberId)
                .toList();
    }

    @Override
    public String findNameByMemberId(String memberId) {
        return findByMemberId(memberId).map(Member::name).orElse(null);
    }

    @Override
    public Double findPriceByNameAndMemberId(String name, String memberId) {
        return findByMemberId(memberId).filter(member -> member.name().equals(name))
                .map(InMemoryMemberRepository::priceOrZero).orElse(null);
    }

    @Override
    public synchronized boolean updateStatus(String memberId, String status) {
        if (memberId == null || memberId.isBlank() || status == null || status.isBlank()) {
            throw new ValidationException("Member ID and status cannot be null or blank");
        }
        Member member = members.get(memberId);
        if (member == null) {
            return false;
        }
        members.put(memberId, storedMember(member, member.id(), status));
        return true;
    }

    @Override
    public String findEmailByMemberId(String memberId) {
        return findByMemberId(memberId).map(Member::email).orElse(null);
    }

    private static void requireMember(Member member) {
        if (member == null) {
            throw new ValidationException("Member data cannot be null");
        }
    }

    private static Member storedMember(Member member, int id, String status) {
        try {
            String price = member.price() == null ? null : Double.toString(Double.parseDouble(member.price()));
            return Member.builder()
                    .memberId(member.memberId())
                    .name(member.name())
                    .databaseId(id)
                    .email(member.email())
                    .address(member.address())
                    .phone(member.phone())
                    .gender(member.gender())
                    .schedule(member.schedule())
                    .startDate(member.startDate())
                    .endDate(member.endDate())
                    .price(price)
                    .status(status)
                    .picture(member.picture() == null ? "" : member.picture())
                    .build();
        } catch (NumberFormatException e) {
            throw new DatabaseException("Failed to execute database update", e);
        }
    }

    private static boolean isPaid(Member member) {
        return MemberStatus.PAID.toDbValue().equals(member.status());
    }

    private static double priceOrZero(Member member) {
        return member.price() == null ? 0.0 : Double.parseDouble(member.price());
    }
}
