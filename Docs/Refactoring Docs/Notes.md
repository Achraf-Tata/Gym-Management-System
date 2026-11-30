Done so far:
- Reorganized the src files
- Resolved import issues that occured after reorganization
- Ported the project from NetBeans to maven

- Added testing and security dependencies the project
- Installed maven wrapper
- Create database schema and mock data in SQL scripts

- Implemented DatabaseConnectionManager (singleton D.P)
- Added automated tests for DatabaseConnectionManager

 (29/11/2026)

- Connected signup, login, and the dashboard to the shared database configuration. MySQL credentials are supplied through environment variables.
- Made welcome email optional for signup and updated the dashboard icon dependency for JavaFX 17.
- Verified signup and login on local MySQL with Java 17. All three automated H2 database tests passed.

