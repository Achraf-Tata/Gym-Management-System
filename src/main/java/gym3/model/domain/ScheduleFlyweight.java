package gym3.model.domain;

import java.time.LocalTime;

/** The label and time range shared by every member booked for the same slot. */
public record ScheduleFlyweight(String label, LocalTime startsAt, LocalTime endsAt) {
}
