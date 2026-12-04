package gym3.repository;

import gym3.config.DatabaseConnectionManager;

public final class H2DAOFactory extends JdbcDAOFactory {
    public static final String URL_PREFIX = "jdbc:h2:";

    public H2DAOFactory(DatabaseConnectionManager database) {
        super(database, URL_PREFIX);
    }
}
