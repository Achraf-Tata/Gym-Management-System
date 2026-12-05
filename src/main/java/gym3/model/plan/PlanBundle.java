package gym3.model.plan;

import gym3.exception.ValidationException;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** A group of plans that run together. The bundle lasts as long as its longest plan. */
public final class PlanBundle extends AbstractMembershipPlan {
    private final List<MembershipPlan> items;

    public PlanBundle(String name, List<? extends MembershipPlan> items) {
        this(copyPlans(items), name);
    }

    private PlanBundle(List<MembershipPlan> items, String name) {
        super(name, items.stream().mapToDouble(MembershipPlan::getPrice).sum(),
                items.stream().map(MembershipPlan::getDescription).collect(Collectors.joining(" + ")),
                items.stream().mapToInt(MembershipPlan::getDurationDays).max().orElseThrow());
        this.items = items;
    }

    private PlanBundle(PlanBundle source) {
        super(source);
        items = copyPlans(source.items);
    }

    public List<MembershipPlan> getItems() {
        return copyPlans(items);
    }

    @Override
    public MembershipPlan copy() {
        return new PlanBundle(this);
    }

    private static List<MembershipPlan> copyPlans(List<? extends MembershipPlan> items) {
        if (items == null || items.isEmpty() || items.stream().anyMatch(Objects::isNull)) {
            throw new ValidationException("A bundle requires at least one plan and no null plans");
        }
        return items.stream().map(MembershipPlan::copy).toList();
    }
}
