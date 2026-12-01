# SRP-03 - Account controllers

I used the Single Responsibility Principle from Lecture 4. A class should have one reason to change. In Lab 3, we separated invoice calculation, presentation, and storage. I used the same idea here to separate the JavaFX screens, account rules, and database queries.

## What I changed and why

- I added `SignupDTO` to carry the signup form values into `AuthService`. The signup controller handles the form and navigation. The service saves the account and asks our existing email service to send the welcome message.
- I moved password checking and updates into `AuthService` so login and password change use the same check. We kept BCrypt for new passwords and kept existing accounts working.
- I added `PasswordResetService` because changes to the form and changes to the verification rules are two different reasons to change. The service sends and checks the code, limits attempts, and expires it. The controller opens the code form after delivery succeeds.
- I added `UserProfileService` for reading and deleting accounts. I added `UserProfile` so the screen gets the name and email without reading the stored password. The delete confirmation stays in the controller.
- I moved the remaining account SQL into `UserRepository` so changes to queries belong in one place. We reused `EmailNotificationService`, `DialogHelper`, and `SceneNavigator` from the earlier DRY refactor.

The Recovery Account controller already shows the About screen and handles back navigation, so its job already fits SRP.

## How I checked it

I added `AccountLifecycleTest` with JUnit, as in Lab 7. I added a separate H2 test configuration so the account tests can create and delete test users without touching the local MySQL database. The tests use fake email delivery to check reset rules and delivery failure.

I ran `.\mvnw.cmd clean test` with Java 17. All 11 tests passed. JavaFX also loaded the seven account views. The [local setup guide](../Run%26Test_signup_login.md) covers MySQL. The live password-reset check also needs a test inbox and SMTP credentials.
