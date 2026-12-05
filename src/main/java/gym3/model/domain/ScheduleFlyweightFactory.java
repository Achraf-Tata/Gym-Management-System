package gym3.model.domain;

import java.util.Optional;

public final class ScheduleFlyweightFactory {
    private ScheduleFlyweightFactory() {
    }

    public static ScheduleFlyweight get(Schedule schedule) {
        return schedule.flyweight();
    }

    public static Optional<ScheduleFlyweight> find(String storedLabel) {
        return Schedule.fromDbValue(storedLabel).map(ScheduleFlyweightFactory::get);
    }
}
