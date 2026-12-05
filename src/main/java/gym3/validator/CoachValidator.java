package gym3.validator;

import java.util.ArrayList;
import java.util.List;

public class CoachValidator {
    public record Form(String coachId, String name, String address, String gender, String phone, String status) {
    }

    private static final List<ValidationRule<Form>> DEFAULT_RULES = List.of(
            new NonEmptyRule("Coach ID").forField(Form::coachId),
            new NonEmptyRule("Coach name").forField(Form::name),
            new NonEmptyRule("Coach address").forField(Form::address),
            new NonEmptyRule("Coach gender").forField(Form::gender),
            new NonEmptyRule("Coach phone").forField(Form::phone),
            new NonEmptyRule("Coach status").forField(Form::status)
    );

    private final CompositeValidator<Form> validator;

    public CoachValidator() {
        this(List.of());
    }

    public CoachValidator(List<? extends ValidationComponent<Form>> additionalRules) {
        List<ValidationComponent<Form>> rules = new ArrayList<>(DEFAULT_RULES);
        rules.addAll(additionalRules);
        validator = new CompositeValidator<>(rules);
    }

    public ValidationResult validate(String coachId, String name, String address, String gender, String phone, String status) {
        return validator.validate(new Form(coachId, name, address, gender, phone, status));
    }
}
