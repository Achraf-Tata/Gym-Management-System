package gym3.model.domain;

import java.util.Arrays;
import java.util.Optional;

public enum Schedule {
    EIGHT_TO_TEN_AM("8am - 10am"),
    TEN_AM_TO_NOON("10am - 12pm"),
    NOON_TO_TWO_PM("12pm - 2pm"),
    TWO_TO_FOUR_PM("2pm - 4pm"),
    FOUR_TO_SIX_PM("4pm - 6pm"),
    SIX_TO_EIGHT_PM("6pm - 8pm"),
    EIGHT_TO_TEN_PM("8pm - 10pm");

    private final String dbValue;

    Schedule(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static Optional<Schedule> fromDbValue(String value) {
        return Arrays.stream(values()).filter(option -> option.dbValue.equals(value)).findFirst();
    }
}
