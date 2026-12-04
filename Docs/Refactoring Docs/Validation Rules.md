# Validation Rules

Member and coach validation used to run through a fixed sequence of checks and return as soon as one failed. Adding a check meant editing that sequence.

I moved the field checks into implementations of `ValidationRule<T>`. Each rule returns an empty `Optional` when the input passes or an error message when it fails. `CompositeValidator` runs all registered rules in order. The result exposes the full list through `getErrorMessages()`, and the current form dialogs still display the first message through `getErrorMessage()`.

| Rule | Where it is used |
| --- | --- |
| `NonEmptyRule` | Required text fields in member and coach forms |
| `EmailFormatRule` | Member email and the existing account email validator |
| `DateOrderRule` | Membership end date must be after its start date |
| `PositiveAmountRule` | Card and online payment totals must be positive and finite |

## Adding a rule

Implement `ValidationRule<MemberValidator.Form>` or `ValidationRule<CoachValidator.Form>` and pass it to the corresponding validator's constructor. For example, `new MemberValidator(List.of(memberIdRule))` runs a new ID rule after the defaults. This follows the Open/Closed Principle by extending validation through rule registration while keeping the validator and existing rules intact.

## Verification

The Maven suite passed all 25 tests on Java 17. The validation tests check error order, additional rules, missing dates, and equal or reversed dates. Same-day memberships now fail during validation because pricing already requires a positive duration. The payment tests check positive totals and rejection of zero, negative, and non-finite totals for both electronic payment methods.
