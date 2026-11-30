package gym3.service.discount;

public class StudentDiscount implements DiscountStrategy {

    @Override
    public double apply(double baseAmount) {
        return Math.max(0.0, baseAmount * 0.90);
    }

    @Override
    public String getName() {
        return "Student Discount (10%)";
    }

    @Override
    public double getDiscountPercentage() {
        return 10.0;
    }
}
