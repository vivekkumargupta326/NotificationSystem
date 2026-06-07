package com.notificationsystem.worker;

import com.notificationsystem.factory.NotificationFactory;
import com.notificationsystem.model.ClientInfo;
import com.notificationsystem.model.DeliveryJob;
import com.notificationsystem.model.DeliveryStatus;
import com.notificationsystem.model.Preferences;
import com.notificationsystem.queue.DeadLetterQueue;
import com.notificationsystem.queue.DeliveryJobQueue;
import com.notificationsystem.queue.RetryJobQueue;
import com.notificationsystem.sender.NotificationSender;
import com.notificationsystem.store.ClientStore;
import com.notificationsystem.store.DeliveryJobStore;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeliveryJobWorkerTest {

    @Test
    void processesDeliveryJobSuccessfully() throws InterruptedException {
        TestContext context = new TestContext();
        AtomicReference<ClientInfo> receivedClient = new AtomicReference<>();
        AtomicReference<String> receivedMessage = new AtomicReference<>();
        NotificationSender sender = (clientInfo, message) -> {
            receivedClient.set(clientInfo);
            receivedMessage.set(message);
        };

        try (DeliveryJobWorker worker = context.worker(sender)) {
            worker.start();

            assertTrue(waitUntil(
                    () -> context.deliveryJob.getDeliveryStatus() == DeliveryStatus.DELIVERED
            ));
        }

        assertSame(context.clientInfo, receivedClient.get());
        assertEquals("hello", receivedMessage.get());
        assertEquals(0, context.deliveryJob.getRetryAttemptCount());
        assertEquals(0, context.retryJobQueue.size());
        assertSame(
                context.deliveryJob,
                context.deliveryJobStore.getByJobId(context.deliveryJob.getDeliveryId())
        );
    }

    @Test
    void movesFailedDeliveryJobToRetryQueue() throws InterruptedException {
        TestContext context = new TestContext();
        NotificationSender sender = (clientInfo, message) -> {
            throw new RuntimeException("send failed");
        };

        try (DeliveryJobWorker worker = context.worker(sender)) {
            worker.start();

            assertTrue(waitUntil(() -> context.retryJobQueue.size() == 1));
        }

        assertEquals(DeliveryStatus.FAILED, context.deliveryJob.getDeliveryStatus());
        assertEquals(1, context.deliveryJob.getRetryAttemptCount());
        assertNotNull(context.deliveryJob.getNextRetryAt());
    }

    private boolean waitUntil(BooleanSupplier condition) throws InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(2).toNanos();
        while (System.nanoTime() < deadline) {
            if (condition.getAsBoolean()) {
                return true;
            }
            Thread.sleep(10);
        }
        return condition.getAsBoolean();
    }

    private static class TestContext {

        private final DeliveryJobQueue deliveryJobQueue = new DeliveryJobQueue();
        private final RetryJobQueue retryJobQueue = new RetryJobQueue(
                Duration.ofMinutes(1),
                new DeadLetterQueue(3)
        );
        private final ClientStore clientStore = new ClientStore();
        private final DeliveryJobStore deliveryJobStore = new DeliveryJobStore();
        private final ClientInfo clientInfo = new ClientInfo();
        private final DeliveryJob deliveryJob = new DeliveryJob();

        private TestContext() {
            clientInfo.setClientId("client-1");
            clientStore.save(clientInfo);

            deliveryJob.setDeliveryId("job-1");
            deliveryJob.setClientId(clientInfo.getClientId());
            deliveryJob.setMessage("hello");
            deliveryJob.setNotificationType(Preferences.EMAIL);
            deliveryJob.setDeliveryStatus(DeliveryStatus.PENDING);
            deliveryJobStore.save(deliveryJob);
            deliveryJobQueue.push(deliveryJob);
        }

        private DeliveryJobWorker worker(NotificationSender sender) {
            NotificationFactory factory = new NotificationFactory() {
                @Override
                public NotificationSender createNotificationSender(Preferences notificationType) {
                    return sender;
                }
            };

            return new DeliveryJobWorker(
                    deliveryJobQueue,
                    retryJobQueue,
                    clientStore,
                    deliveryJobStore,
                    factory
            );
        }
    }
}
