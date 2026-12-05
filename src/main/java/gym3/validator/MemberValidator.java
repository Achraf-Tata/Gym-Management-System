package gym3.validator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MemberValidator {
    public record Form(String email, String memberId, String name, String address, String phone,
                       String gender, String schedule, LocalDate startDate, LocalDate endDate, String status) {
    }

    private static final List<ValidationRule<Form>> DEFAULT_RULES = List.of(
            new EmailFormatRule().forField(Form::email),
            new NonEmptyRule("Member ID").forField(Form::memberId),
            new NonEmptyRule("Member name").forField(Form::name),
            new NonEmptyRule("Member address").forField(Form::address),
            new NonEmptyRule("Member phone").forField(Form::phone),
            new NonEmptyRule("Member gender").forField(Form::gender),
            new NonEmptyRule("Member schedule").forField(Form::schedule),
            form -> form.startDate() == null ? Optional.of("Start date is required.") : Optional.empty(),
            form -> form.endDate() == null ? Optional.of("End date is required.") : Optional.empty(),
            new DateOrderRule<>(Form::startDate, Form::endDate),
            new NonEmptyRule("Member status").forField(Form::status)
    );

    private final CompositeValidator<Form> validator;

    public MemberValidator() {
        this(List.of());
    }

    public MemberValidator(List<? extends ValidationComponent<Form>> additionalRules) {
        List<ValidationComponent<Form>> rules = new ArrayList<>(DEFAULT_RULES);
        rules.addAll(additionalRules);
        validator = new CompositeValidator<>(rules);
    }

    public ValidationResult validate(String email, String memberId, String name, String address,
                                     String phone, String gender, String schedule,
                                     LocalDate startDate, LocalDate endDate, String status) {
        return validator.validate(new Form(email, memberId, name, address, phone, gender, schedule,
                startDate, endDate, status));
    }
}
