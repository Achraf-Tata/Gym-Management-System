package gym3.service.discount;

public interface DiscountStrategy {

    double apply(double baseAmount);

    String getName();

    double getDiscountPercentage();
}
