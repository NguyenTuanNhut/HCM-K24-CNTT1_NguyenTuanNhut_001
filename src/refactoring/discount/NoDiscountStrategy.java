package refactoring.discount;

public class NoDiscountStrategy implements VoucherDiscountStrategy {
    @Override
    public double applyDiscount(double total) {
        return total;
    }
}
