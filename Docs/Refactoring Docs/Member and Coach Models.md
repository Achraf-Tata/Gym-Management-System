# Member and Coach Models

I used the Single Responsibility Principle from Lecture 4. In Lab 3, we separated invoice data from how it was displayed. I applied the same idea to the member, coach, and payment tables.

- I added plain Java `Member` and `Coach` records so the repositories and services work with gym data.
- I added `MemberRow` and `CoachRow` to give JavaFX the values it needs. Changes to table bindings now belong in the presentation layer.
- I updated the dashboard to use these rows and removed the old classes after moving their callers.

I ran the 11 Maven tests on Java 17. I also checked adding, editing, and deleting members and coaches with H2 and verified the displayed values, search, sorting, and row selection in all three dashboard tables.
