package refactoring;

import refactoring.discount.VoucherDiscountFactory;
import refactoring.payment.PaymentStrategyFactory;
import refactoring.notification.EmailNotificationService;
import refactoring.notification.SMSNotificationService;
import refactoring.notification.NotificationService;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        // Giả lập dữ liệu
        User user = new User("nguyentuannhut@example.com", 1);
        Item item1 = new Item(100000, 2); // 200,000 VND
        Item item2 = new Item(50000, 1);  // 50,000 VND
        Cart cart = new Cart(Arrays.asList(item1, item2));

        // Khởi tạo các Factory & Service phụ thuộc
        VoucherDiscountFactory voucherFactory = new VoucherDiscountFactory();
        PaymentStrategyFactory paymentFactory = new PaymentStrategyFactory();
        NotificationService emailService = new EmailNotificationService();
        NotificationService smsService = new SMSNotificationService();

        // 1. Test case 1: Voucher VIP + Thanh toán Momo + Gửi Email
        System.out.println("=== TEST CASE 1: VIP + MOMO + EMAIL ===");
        OrderService orderServiceEmail = new OrderService(voucherFactory, paymentFactory, emailService);
        Order order1 = orderServiceEmail.checkout(cart, user, "MOMO", "VIP_SUMMER");
        System.out.println("Total: " + order1.getTotal() + " VND | Status: " + order1.getStatus());

        // 2. Test case 2: Voucher FREESHIP + Thanh toán VNPay + Gửi SMS (Hoán đổi dễ dàng)
        System.out.println("\n=== TEST CASE 2: FREESHIP + VNPAY + SMS ===");
        OrderService orderServiceSMS = new OrderService(voucherFactory, paymentFactory, smsService);
        Order order2 = orderServiceSMS.checkout(cart, user, "VNPAY", "FREESHIP_NEWYEAR");
        System.out.println("Total: " + order2.getTotal() + " VND | Status: " + order2.getStatus());

        // 3. Test case 3: Kiểm tra khi User bị khóa
        System.out.println("\n=== TEST CASE 3: USER LOCKED ===");
        User lockedUser = new User("locked@example.com", 0);
        try {
            orderServiceEmail.checkout(cart, lockedUser, "MOMO", null);
        } catch (Exception e) {
            System.out.println("Caught expected exception: " + e.getMessage());
        }
    }
}
