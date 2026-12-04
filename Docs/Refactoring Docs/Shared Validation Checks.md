# Shared Validation Checks

`ValidationUtils` already owned the email, phone, and required-field helpers. The positive-number helper and the payment rule now share a finite, positive amount check. Text such as `Infinity` or `1e999` fails the same check as a non-finite total passed directly to a payment processor.

Parameterized tests cover blank fields, trim behavior, email and phone format boundaries, and numeric edge cases. Card and online payments still use their existing rejection messages.

The member, coach, and user repositories already delegate query execution to `JdbcHelper` and use `RowMapper` to map rows. The existing repository contract tests exercise that path on H2.
