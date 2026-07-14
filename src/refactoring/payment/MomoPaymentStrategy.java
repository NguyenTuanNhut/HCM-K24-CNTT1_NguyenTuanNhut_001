package refactoring.payment;

public class MomoPaymentStrategy implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("Connecting to Momo API to pay " + amount + "...");
    }
}
