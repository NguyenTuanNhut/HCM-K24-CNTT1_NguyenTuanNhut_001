package refactoring.payment;

public class PaymentStrategyFactory {
    public PaymentStrategy getStrategy(String paymentMethod) {
        if (paymentMethod == null) {
            throw new RuntimeException("Payment not supported");
        }
        switch (paymentMethod.toUpperCase()) {
            case "MOMO":
                return new MomoPaymentStrategy();
            case "VNPAY":
                return new VNPayPaymentStrategy();
            default:
                throw new RuntimeException("Payment not supported");
        }
    }
}
