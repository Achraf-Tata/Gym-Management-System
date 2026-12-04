# Dashboard Search and Dates

The member, coach, and payment tables now bind search once when the dashboard opens. Refreshing rows updates the source lists, so the current search and sort stay applied. Services check the searchable fields with a shared stream predicate. Member and payment searches match the displayed membership ID as well as the numeric database key.

Member dates now travel as `LocalDate` between the form, services, and repositories. JDBC translates them to and from SQL `DATE`, and the tables display ISO dates. Selecting a member with a missing date clears that date picker.

Login already reaches the configured database directly and reports connection failures. The existing login flow was verified through the account lifecycle tests.
