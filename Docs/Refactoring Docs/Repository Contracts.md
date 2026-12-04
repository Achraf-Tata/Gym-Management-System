# Member and User Repository Contracts

Services now accept `MemberRepository` or `UserRepository` through their constructors. Each interface has a JDBC implementation and an in-memory implementation. The application uses JDBC with its configured database. The contract tests use H2 and fresh in-memory repositories, so each test starts with empty storage.

| Operation | Member repository | User repository |
| --- | --- | --- |
| Look up a missing record by ID or email | `Optional.empty()` | `Optional.empty()` |
| Insert a duplicate ID or email | `DatabaseException` | `false` |
| Delete a record | `true` if removed, `false` if missing | `true` if removed, `false` if missing |

Both implementations leave the stored record intact after a duplicate insert. JDBC wraps SQL failures in `DatabaseException` and recognizes the duplicate-key codes for MySQL and H2 when saving an account. Other constraint failures surface as errors. The in-memory user repository copies mutable user data on save and read so changes to a returned object do not change storage.

The Liskov Substitution Principle applies to each column in the table. Replacing JDBC with in-memory storage preserves the behavior that services depend on. The tests also cover member updates and payment totals, plus password replacement when the stored value still matches.

All 49 Maven tests passed on Java 17. The 10 shared repository cases also passed on a disposable MySQL 8.0 database.
