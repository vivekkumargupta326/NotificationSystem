package com.notificationsystem.factory;

import com.notificationsystem.model.Preferences;
import com.notificationsystem.sender.EmailNotificationSender;
import com.notificationsystem.sender.NotificationSender;
import com.notificationsystem.sender.PushNotificationSender;
import com.notificationsystem.sender.SmsNotificationSender;

import java.util.Objects;

public class NotificationFactory {

    public NotificationSender createNotificationSender(Preferences notificationType) {
        Objects.requireNonNull(notificationType, "Notification type cannot be null");

        return switch (notificationType) {
            case EMAIL -> new EmailNotificationSender();
            case SMS -> new SmsNotificationSender();
            case PUSH -> new PushNotificationSender();
        };
    }
}
