package gym3.viewmodel;

import gym3.model.domain.Coach;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.util.function.Function;

public record CoachRow(Coach coach) {
    public ReadOnlyStringProperty cellValue(Function<Coach, String> field) {
        return new ReadOnlyStringWrapper(field.apply(coach)).getReadOnlyProperty();
    }
}
