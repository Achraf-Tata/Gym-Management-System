package gym3.service.discount;

public class VIPDiscount implements DiscountStrategy {

    @Override
    public double apply(double baseAmount) {
        return Math.max(0.0, baseAmount * 0.80);
    }

    @Override
    public String getName() {
        return "VIP Discount (20%)";
    }

    @Override
    public double getDiscountPercentage() {
        return 20.0;
    }
}
