package gym3.validator;

import gym3.exception.ValidationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleSupplier;
import java.util.function.Predicate;

public class MemberValidator {
    public record Form(String email, String memberId, String name, String address, String phone,
                       String gender, String schedule, LocalDate startDate, LocalDate endDate, String status) {
    }

    private static final ValidationRule<Form> EMAIL_FORMAT = new EmailFormatRule().forField(Form::email);
    private static final ValidationRule<Form> DATE_ORDER = new DateOrderRule<>(Form::startDate, Form::endDate);
    private static final ValidationRule<Form> STATUS_REQUIRED = new NonEmptyRule("Member status").forField(Form::status);
    private static final List<ValidationRule<Form>> REQUIRED_FIELDS = List.of(
            new NonEmptyRule("Member ID").forField(Form::memberId),
            new NonEmptyRule("Member name").forField(Form::name),
            new NonEmptyRule("Member address").forField(Form::address),
            new NonEmptyRule("Member phone").forField(Form::phone),
            new NonEmptyRule("Member gender").forField(Form::gender),
            new NonEmptyRule("Member schedule").forField(Form::schedule),
            form -> form.startDate() == null ? Optional.of("Start date is required.") : Optional.empty(),
            form -> form.endDate() == null ? Optional.of("End date is required.") : Optional.empty()
    );

    private final CompositeValidator<Form> registrationFields;
    private final CompositeValidator<Form> registrationDetails;
    private final CompositeValidator<Form> validator;

    public MemberValidator() {
        this(List.of());
    }

    public MemberValidator(List<? extends ValidationComponent<Form>> additionalRules) {
        List<ValidationComponent<Form>> rules = new ArrayList<>();
        rules.add(EMAIL_FORMAT);
        rules.addAll(REQUIRED_FIELDS);
        rules.add(DATE_ORDER);
        rules.add(STATUS_REQUIRED);
        rules.addAll(additionalRules);
        validator = new CompositeValidator<>(rules);

        List<ValidationComponent<Form>> fields = new ArrayList<>(REQUIRED_FIELDS);
        fields.add(new NonEmptyRule("Member email").forField(Form::email));
        fields.add(STATUS_REQUIRED);
        registrationFields = new CompositeValidator<>(fields);
        List<ValidationComponent<Form>> details = new ArrayList<>();
        details.add(DATE_ORDER);
        details.addAll(additionalRules);
        registrationDetails = new CompositeValidator<>(details);
    }

    public ValidationResult validate(String email, String memberId, String name, String address,
                                     String phone, String gender, String schedule,
                                     LocalDate startDate, LocalDate endDate, String status) {
        return validator.validate(new Form(email, memberId, name, address, phone, gender, schedule,
                startDate, endDate, status));
    }

    public double registrationPrice(Form form, Predicate<String> emailExists, DoubleSupplier calculatePrice) {
        ValidationComponent<Form> uniqueEmail = input -> emailExists.test(input.email().trim())
                ? List.of("That email is already registered to a member.") : List.of();

        var unique = new ValidationHandler<>(uniqueEmail, input -> {
            double price = calculatePrice.getAsDouble();
            if (!Double.isFinite(price) || price < 0) {
                throw new ValidationException("Membership price must be finite and non-negative.");
            }
            return price;
        });
        var details = new ValidationHandler<>(registrationDetails, unique);
        var email = new ValidationHandler<>(EMAIL_FORMAT, details);
        return new ValidationHandler<>(registrationFields, email).applyAsDouble(form);
    }
}
