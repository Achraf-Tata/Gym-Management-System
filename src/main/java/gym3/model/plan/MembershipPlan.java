package gym3.model.plan;

public interface MembershipPlan {

    MembershipPlan copy();

    String getName();

    double getPrice();

    void setPrice(double price);

    String getDescription();

    void setDescription(String description);

    int getDurationDays();

    void setDurationDays(int durationDays);
}
