package gym3.repository;

import gym3.config.DatabaseConnectionManager;

public final class MySQLDAOFactory extends JdbcDAOFactory {
    public static final String URL_PREFIX = "jdbc:mysql:";

    public MySQLDAOFactory(DatabaseConnectionManager database) {
        super(database, URL_PREFIX);
    }
}
