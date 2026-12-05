package gym3.model.domain;

import java.util.Arrays;
import java.util.Optional;

public enum MemberStatus {
    PAID("Paid"),
    DUE("Due"),
    SUSPENDED("Suspended");

    private final String dbValue;

    MemberStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static Optional<MemberStatus> fromDbValue(String value) {
        return Arrays.stream(values()).filter(option -> option.dbValue.equals(value)).findFirst();
    }
}
