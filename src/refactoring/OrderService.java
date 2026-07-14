package refactoring;

import refactoring.discount.VoucherDiscountFactory;
import refactoring.discount.VoucherDiscountStrategy;
import refactoring.payment.PaymentStrategy;
import refactoring.payment.PaymentStrategyFactory;
import refactoring.notification.NotificationService;

public class OrderService {
    private final VoucherDiscountFactory voucherDiscountFactory;
    private final PaymentStrategyFactory paymentStrategyFactory;
    private final NotificationService notificationService;

    // Constructor Injection giúp dễ dàng Mocking/Unit Test và tăng tính linh hoạt
    public OrderService(VoucherDiscountFactory voucherDiscountFactory,
                        PaymentStrategyFactory paymentStrategyFactory,
                        NotificationService notificationService) {
        this.voucherDiscountFactory = voucherDiscountFactory;
        this.paymentStrategyFactory = paymentStrategyFactory;
        this.notificationService = notificationService;
    }

    public Order checkout(Cart cart, User user, String paymentMethod, String voucherCode) {
        // 1. Kiểm tra trạng thái người dùng (Validation)
        if (user.getStatus() != 1) {
            throw new RuntimeException("User locked");
        }

        // 2. Tính tổng tiền (Nguyên lý Information Expert - Cart tự tính toán giá trị của mình)
        double total = cart.calculateTotal();

        // 3. Áp dụng mã giảm giá (Strategy Pattern + Factory Pattern)
        VoucherDiscountStrategy discountStrategy = voucherDiscountFactory.getStrategy(voucherCode);
        total = discountStrategy.applyDiscount(total);

        // 4. Xử lý thanh toán (Strategy Pattern + Factory Pattern)
        PaymentStrategy paymentStrategy = paymentStrategyFactory.getStrategy(paymentMethod);
        paymentStrategy.pay(total);

        // 5. Gửi thông báo (Dễ dàng thay đổi từ Email sang SMS mà không sửa đổi hàm checkout)
        notificationService.sendNotification(user, "Order details: Total amount to pay is " + total);

        return new Order(user, total, "SUCCESS");
    }
}
