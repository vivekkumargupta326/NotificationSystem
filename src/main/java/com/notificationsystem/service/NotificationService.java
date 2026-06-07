package com.notificationsystem.service;

import com.notificationsystem.model.ClientInfo;
import com.notificationsystem.model.DeliveryJob;
import com.notificationsystem.model.DeliveryStatus;
import com.notificationsystem.model.Preferences;
import com.notificationsystem.queue.DeliveryJobQueue;
import com.notificationsystem.store.ClientStore;
import com.notificationsystem.store.DeliveryJobStore;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class NotificationService {

    private final ClientStore clientStore;
    private final DeliveryJobStore deliveryJobStore;
    private final DeliveryJobQueue deliveryJobQueue;

    public NotificationService(
            ClientStore clientStore,
            DeliveryJobStore deliveryJobStore,
            DeliveryJobQueue deliveryJobQueue
    ) {
        this.clientStore = Objects.requireNonNull(clientStore, "Client store cannot be null");
        this.deliveryJobStore = Objects.requireNonNull(
                deliveryJobStore,
                "Delivery job store cannot be null"
        );
        this.deliveryJobQueue = Objects.requireNonNull(
                deliveryJobQueue,
                "Delivery job queue cannot be null"
        );
    }

    public void sendNotification(String clientId, String message) {
        ClientInfo clientInfo = clientStore.getByClientId(clientId);

        if (clientInfo == null) {
            throw new IllegalArgumentException("Client not found for clientId: " + clientId);
        }

        List<Preferences> preferences = clientInfo.getPreferences();
        if (preferences == null) {
            return;
        }

        for (Preferences preference : preferences) {
            DeliveryJob deliveryJob = createDeliveryJob(clientId, message, preference);
            deliveryJobStore.save(deliveryJob);
            deliveryJobQueue.push(deliveryJob);
        }
    }

    private DeliveryJob createDeliveryJob(
            String clientId,
            String message,
            Preferences notificationType
    ) {
        DeliveryJob deliveryJob = new DeliveryJob();
        deliveryJob.setDeliveryId(UUID.randomUUID().toString());
        deliveryJob.setClientId(clientId);
        deliveryJob.setMessage(message);
        deliveryJob.setNotificationType(notificationType);
        deliveryJob.setRetryAttemptCount(0);
        deliveryJob.setNextRetryAt(null);
        deliveryJob.setDeliveryStatus(DeliveryStatus.PENDING);
        return deliveryJob;
    }
}
