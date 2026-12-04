# Gym Account Identity

`GymAccount` gives members, coaches, and dashboard admins the same read-only identity contract. A caller can read `getDisplayName()` and the other identity fields through the base type without checking the subtype. That is the Liskov Substitution Principle in this design. Subscription dates, schedule, and price belong to `Member`.

| Account | ID exposed by `accountId()` |
| --- | --- |
| Member | Membership ID. The numeric database key remains available through `id()`. |
| Coach | Coach ID |
| Admin | Email, the key in the existing user table |

The dashboard and My Profile use `Admin` for the signed-in profile. They read its display name from the same method as the other subtypes. Email, phone, and gender can be absent according to the data available for each account.

The Java 17 Maven suite passed all 26 tests. The new test reads identity from all three subtypes in a single `List<GymAccount>`. The account lifecycle tests cover loading and deleting the saved profile.
