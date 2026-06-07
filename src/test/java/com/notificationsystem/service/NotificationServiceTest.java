package com.notificationsystem.service;

import com.notificationsystem.model.ClientInfo;
import com.notificationsystem.model.DeliveryJob;
import com.notificationsystem.model.DeliveryStatus;
import com.notificationsystem.model.Preferences;
import com.notificationsystem.queue.DeliveryJobQueue;
import com.notificationsystem.store.ClientStore;
import com.notificationsystem.store.DeliveryJobStore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NotificationServiceTest {

    @Test
    void createsAndStoresOneDeliveryJobForEachClientPreference() {
        ClientStore clientStore = new ClientStore();
        DeliveryJobStore deliveryJobStore = new DeliveryJobStore();
        DeliveryJobQueue deliveryJobQueue = new DeliveryJobQueue();
        NotificationService notificationService = new NotificationService(
                clientStore,
                deliveryJobStore,
                deliveryJobQueue
        );

        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setClientId("client-1");
        clientInfo.setPreferences(List.of(Preferences.EMAIL, Preferences.PUSH));
        clientStore.save(clientInfo);

        notificationService.sendNotification("client-1", "System maintenance");

        assertEquals(2, deliveryJobQueue.size());
        assertEquals(2, deliveryJobStore.getAll().size());

        DeliveryJob emailJob = deliveryJobQueue.poll();
        DeliveryJob pushJob = deliveryJobQueue.poll();

        assertJob(emailJob, Preferences.EMAIL);
        assertJob(pushJob, Preferences.PUSH);
        assertNotNull(deliveryJobStore.getByJobId(emailJob.getDeliveryId()));
        assertNotNull(deliveryJobStore.getByJobId(pushJob.getDeliveryId()));
    }

    @Test
    void rejectsUnknownClient() {
        NotificationService notificationService = new NotificationService(
                new ClientStore(),
                new DeliveryJobStore(),
                new DeliveryJobQueue()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.sendNotification("missing-client", "message")
        );
    }

    private void assertJob(DeliveryJob deliveryJob, Preferences notificationType) {
        assertNotNull(deliveryJob.getDeliveryId());
        assertEquals("client-1", deliveryJob.getClientId());
        assertEquals("System maintenance", deliveryJob.getMessage());
        assertEquals(notificationType, deliveryJob.getNotificationType());
        assertEquals(DeliveryStatus.PENDING, deliveryJob.getDeliveryStatus());
        assertEquals(0, deliveryJob.getRetryAttemptCount());
        assertNull(deliveryJob.getNextRetryAt());
    }
}
