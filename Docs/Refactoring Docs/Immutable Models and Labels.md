# Immutable Models and Stored Labels

An account read from the repository is now an immutable snapshot. A password change replaces the stored account after checking the previous password, so an earlier snapshot keeps its original values. Repository list queries also return immutable snapshots. A receipt requires a transaction ID and payment method when it is created.

`MemberStatus`, `CoachStatus`, and `Schedule` define the configured choices. Billing and dashboard totals use the status values from the enums, and the forms use their existing display labels. Database rows keep those same strings. Older labels such as `Morning` can still be loaded and displayed.

The repository tests check list immutability, conditional password updates, and status-based counts. The label and receipt tests cover database text mapping and required receipt fields.
