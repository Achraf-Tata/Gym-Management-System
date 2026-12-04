# Gym Account Contract

Every `GymAccount` must have an account ID and display name. The database already requires both for members, coaches, and admins. The base constructor now rejects a null ID or name with `Objects.requireNonNull`, so the invariant also holds when a caller creates an account directly.

After construction, `accountId()` and `getDisplayName()` always return non-null values. Both accessors are final, which gives callers the same postconditions for every subtype. Email, phone, and gender may be absent depending on the data available for that account.

The subtype override review covered `equals()` and `hashCode()`. All three implementations accept comparisons with null or unrelated values and produce matching hashes for equal accounts. `GymAccountContractTest` checks those behaviors, the constructor preconditions, and the identity guarantees across a mixed list. All 29 Maven tests passed on Java 17.
