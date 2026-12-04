package gym3.viewmodel;

import gym3.model.domain.Member;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.util.function.Function;

public record MemberRow(Member member) {
    public ReadOnlyStringProperty cellValue(Function<Member, ?> field) {
        Object value = field.apply(member);
        return new ReadOnlyStringWrapper(value == null ? null : value.toString()).getReadOnlyProperty();
    }
}
