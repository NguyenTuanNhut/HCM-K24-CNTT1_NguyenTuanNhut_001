package refactoring.notification;

import refactoring.User;

public interface NotificationService {
    void sendNotification(User user, String message);
}
