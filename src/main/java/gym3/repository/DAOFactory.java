package gym3.repository;

/** Creates repositories that share a database configuration. */
public interface DAOFactory {
    UserRepository userRepository();

    MemberRepository memberRepository();

    CoachRepository coachRepository();
}
