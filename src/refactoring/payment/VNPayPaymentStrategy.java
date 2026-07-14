package refactoring.payment;

public class VNPayPaymentStrategy implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("Connecting to VNPay API to pay " + amount + "...");
    }
}
