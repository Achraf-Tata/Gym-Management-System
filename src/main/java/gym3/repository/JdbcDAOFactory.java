package gym3.repository;

import gym3.config.DatabaseConnectionManager;
import gym3.exception.DatabaseException;

abstract class JdbcDAOFactory implements DAOFactory {
    private final JdbcHelper jdbc;

    JdbcDAOFactory(DatabaseConnectionManager database, String urlPrefix) {
        if (!database.getUrl().startsWith(urlPrefix)) {
            throw new DatabaseException("Expected a database URL starting with " + urlPrefix);
        }
        jdbc = new JdbcHelper(database::getConnection);
    }

    @Override
    public UserRepository userRepository() {
        return new JdbcUserRepository(jdbc);
    }

    @Override
    public MemberRepository memberRepository() {
        return new JdbcMemberRepository(jdbc);
    }

    @Override
    public CoachRepository coachRepository() {
        return new CoachRepository(jdbc);
    }
}
