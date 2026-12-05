package gym3.repository;

import gym3.model.IncomeSummary;
import gym3.model.domain.Member;

import java.util.List;
import java.util.Optional;

/** Storage operations for members and their payments. List queries return immutable snapshots. */
public interface MemberRepository {
    List<Member> findAll();

    /** Returns an empty result for a missing, null, or blank member ID. */
    Optional<Member> findByMemberId(String memberId);

    /** Checks for an existing member email, ignoring case and surrounding spaces. */
    boolean existsByEmail(String email);

    /** Adds a member. A duplicate member ID raises a DatabaseException. */
    boolean save(Member member);

    /** Updates an existing member and returns false when the member is missing. */
    boolean update(Member member);

    /** Restores a deleted row with its original numeric ID. An existing row is never replaced. */
    boolean restore(Member member);

    /** Returns true only when a member was deleted. */
    boolean deleteByMemberId(String memberId);

    int countPaidMembers();

    double sumPaidMemberPrices();

    List<IncomeSummary> findIncomeByStartDate(int limit);

    List<String> findMemberIdsByStatus(String status);

    String findNameByMemberId(String memberId);

    Double findPriceByNameAndMemberId(String name, String memberId);

    boolean updateStatus(String memberId, String status);

    String findEmailByMemberId(String memberId);
}
