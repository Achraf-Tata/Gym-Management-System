package gym3.model.domain;

import java.util.Arrays;
import java.util.Optional;

public enum CoachStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive");

    private final String dbValue;

    CoachStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static Optional<CoachStatus> fromDbValue(String value) {
        return Arrays.stream(values()).filter(option -> option.dbValue.equals(value)).findFirst();
    }
}
