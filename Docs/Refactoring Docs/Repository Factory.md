# Repository Factory

`DAOFactory` creates the user, member, and coach repositories for a single database configuration. `ServiceFactory` selects the MySQL or H2 family using `db.url`. Each family passes the same connection provider to its repositories and reuses the existing JDBC queries.

The app uses the MySQL configuration. Tests can initialize `DatabaseConnectionManager` with the H2 configuration before requesting the repositories. The factory test checks the default MySQL selection and writes and reads through all three H2 repositories.
