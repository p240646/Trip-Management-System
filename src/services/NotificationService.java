package services;

import models.Notification;
import models.User;
import java.util.ArrayList;
import java.util.List;

public class NotificationService {
    private List<Notification> notifications;

    public NotificationService() {
        notifications = new ArrayList<>();
    }

    public void sendNotification(String message, User recipient, String channel) {
        Notification notification = new Notification(
            String.valueOf(notifications.size() + 1),
            message,
            recipient,
            channel
        );
        notifications.add(notification);
        System.out.println("[NOTIFICATION - " + channel + "] To: " + recipient.getEmail() + " | " + message);
    }

    public List<Notification> getNotificationsForUser(User user) {
        List<Notification> result = new ArrayList<>();
        for (Notification n : notifications) {
            if (n.getRecipient().getId().equals(user.getId())) {
                result.add(n);
            }
        }
        return result;
    }
}
