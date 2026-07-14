package refactoring.discount;

public class VIPDiscountStrategy implements VoucherDiscountStrategy {
    @Override
    public double applyDiscount(double total) {
        return total * 0.8;
    }
}
