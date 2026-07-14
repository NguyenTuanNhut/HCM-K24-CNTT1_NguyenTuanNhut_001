package refactoring.notification;

import refactoring.User;

public class SMSNotificationService implements NotificationService {
    @Override
    public void sendNotification(User user, String message) {
        System.out.println("Sending SMS to user about order details: " + message);
    }
}
