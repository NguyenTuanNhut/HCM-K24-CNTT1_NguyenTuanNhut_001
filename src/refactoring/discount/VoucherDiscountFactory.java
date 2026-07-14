package refactoring.discount;

public class VoucherDiscountFactory {
    public VoucherDiscountStrategy getStrategy(String voucherCode) {
        if (voucherCode == null) {
            return new NoDiscountStrategy();
        }
        if (voucherCode.startsWith("VIP")) {
            return new VIPDiscountStrategy();
        }
        if (voucherCode.startsWith("FREESHIP")) {
            return new FreeshipDiscountStrategy();
        }
        return new NoDiscountStrategy();
    }
}
