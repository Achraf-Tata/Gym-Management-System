package gym3.model.domain;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.Optional;

public enum Schedule {
    EIGHT_TO_TEN_AM("8am - 10am", 8, 10),
    TEN_AM_TO_NOON("10am - 12pm", 10, 12),
    NOON_TO_TWO_PM("12pm - 2pm", 12, 14),
    TWO_TO_FOUR_PM("2pm - 4pm", 14, 16),
    FOUR_TO_SIX_PM("4pm - 6pm", 16, 18),
    SIX_TO_EIGHT_PM("6pm - 8pm", 18, 20),
    EIGHT_TO_TEN_PM("8pm - 10pm", 20, 22);

    private final ScheduleFlyweight flyweight;

    Schedule(String dbValue, int startHour, int endHour) {
        flyweight = new ScheduleFlyweight(dbValue, LocalTime.of(startHour, 0), LocalTime.of(endHour, 0));
    }

    ScheduleFlyweight flyweight() {
        return flyweight;
    }

    public String toDbValue() {
        return flyweight.label();
    }

    public static Optional<Schedule> fromDbValue(String value) {
        return Arrays.stream(values()).filter(option -> option.toDbValue().equals(value)).findFirst();
    }
}
