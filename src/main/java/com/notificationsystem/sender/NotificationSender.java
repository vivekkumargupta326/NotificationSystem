package com.notificationsystem.sender;

import com.notificationsystem.model.ClientInfo;

public interface NotificationSender {

    void sendNotification(ClientInfo clientInfo, String message);
}
