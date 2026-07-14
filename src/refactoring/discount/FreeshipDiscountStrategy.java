package refactoring.discount;

public class FreeshipDiscountStrategy implements VoucherDiscountStrategy {
    @Override
    public double applyDiscount(double total) {
        return Math.max(0, total - 30000);
    }
}
