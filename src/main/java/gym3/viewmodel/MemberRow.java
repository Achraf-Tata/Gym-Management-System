package gym3.viewmodel;

import gym3.model.domain.Member;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.util.function.Function;

public record MemberRow(Member member) {
    public ReadOnlyStringProperty cellValue(Function<Member, String> field) {
        return new ReadOnlyStringWrapper(field.apply(member)).getReadOnlyProperty();
    }
}
