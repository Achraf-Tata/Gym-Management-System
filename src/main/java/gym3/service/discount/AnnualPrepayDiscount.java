package gym3.service.discount;

public class AnnualPrepayDiscount implements DiscountStrategy {

    @Override
    public double apply(double baseAmount) {
        return Math.max(0.0, baseAmount * 0.85);
    }

    @Override
    public String getName() {
        return "Annual Prepay Discount (15%)";
    }

    @Override
    public double getDiscountPercentage() {
        return 15.0;
    }
}
