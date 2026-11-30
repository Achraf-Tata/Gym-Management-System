package gym3.service.discount;

public class NoDiscount implements DiscountStrategy {

    @Override
    public double apply(double baseAmount) {
        return Math.max(0.0, baseAmount);
    }

    @Override
    public String getName() {
        return "No Discount";
    }

    @Override
    public double getDiscountPercentage() {
        return 0.0;
    }
}
