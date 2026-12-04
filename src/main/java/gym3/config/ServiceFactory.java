package gym3.config;

import gym3.exception.DatabaseException;
import gym3.repository.DAOFactory;
import gym3.repository.H2DAOFactory;
import gym3.repository.MySQLDAOFactory;

public final class ServiceFactory {
    private ServiceFactory() {
    }

    public static DAOFactory repositories() {
        DatabaseConnectionManager database = DatabaseConnectionManager.getInstance();
        String url = database.getUrl();
        if (url.startsWith(MySQLDAOFactory.URL_PREFIX)) {
            return new MySQLDAOFactory(database);
        }
        if (url.startsWith(H2DAOFactory.URL_PREFIX)) {
            return new H2DAOFactory(database);
        }
        throw new DatabaseException("The configured database must use a MySQL or H2 JDBC URL.");
    }
}
