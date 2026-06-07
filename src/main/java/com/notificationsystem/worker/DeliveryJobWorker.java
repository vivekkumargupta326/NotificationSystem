package com.notificationsystem.worker;

import com.notificationsystem.factory.NotificationFactory;
import com.notificationsystem.model.ClientInfo;
import com.notificationsystem.model.DeliveryJob;
import com.notificationsystem.model.DeliveryStatus;
import com.notificationsystem.queue.DeliveryJobQueue;
import com.notificationsystem.queue.RetryJobQueue;
import com.notificationsystem.sender.NotificationSender;
import com.notificationsystem.store.ClientStore;
import com.notificationsystem.store.DeliveryJobStore;

import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class DeliveryJobWorker implements AutoCloseable {

    private static final long POLLING_INTERVAL_MILLIS = 100L;

    private final DeliveryJobQueue deliveryJobQueue;
    private final RetryJobQueue retryJobQueue;
    private final ClientStore clientStore;
    private final DeliveryJobStore deliveryJobStore;
    private final NotificationFactory notificationFactory;
    private final ScheduledExecutorService scheduler;
    private final AtomicBoolean started = new AtomicBoolean(false);

    public DeliveryJobWorker(
            DeliveryJobQueue deliveryJobQueue,
            RetryJobQueue retryJobQueue,
            ClientStore clientStore,
            DeliveryJobStore deliveryJobStore,
            NotificationFactory notificationFactory
    ) {
        this.deliveryJobQueue = Objects.requireNonNull(
                deliveryJobQueue,
                "Delivery job queue cannot be null"
        );
        this.retryJobQueue = Objects.requireNonNull(
                retryJobQueue,
                "Retry job queue cannot be null"
        );
        this.clientStore = Objects.requireNonNull(clientStore, "Client store cannot be null");
        this.deliveryJobStore = Objects.requireNonNull(
                deliveryJobStore,
                "Delivery job store cannot be null"
        );
        this.notificationFactory = Objects.requireNonNull(
                notificationFactory,
                "Notification factory cannot be null"
        );
        this.scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "delivery-job-worker");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void start() {
        if (!started.compareAndSet(false, true)) {
            return;
        }

        scheduler.scheduleAtFixedRate(
                this::pollAndProcess,
                0,
                POLLING_INTERVAL_MILLIS,
                TimeUnit.MILLISECONDS
        );
    }

    public void stop() {
        scheduler.shutdown();
    }

    private void pollAndProcess() {
        DeliveryJob deliveryJob = deliveryJobQueue.poll();
        if (deliveryJob == null) {
            return;
        }

        try {
            deliveryJob.setDeliveryStatus(DeliveryStatus.IN_PROGRESS);
            deliveryJobStore.save(deliveryJob);

            ClientInfo clientInfo = clientStore.getByClientId(deliveryJob.getClientId());
            if (clientInfo == null) {
                throw new IllegalStateException(
                        "Client not found for clientId: " + deliveryJob.getClientId()
                );
            }

            NotificationSender notificationSender =
                    notificationFactory.createNotificationSender(
                            deliveryJob.getNotificationType()
                    );
            notificationSender.sendNotification(clientInfo, deliveryJob.getMessage());

            deliveryJob.setDeliveryStatus(DeliveryStatus.DELIVERED);
            deliveryJob.setNextRetryAt(null);
            deliveryJobStore.save(deliveryJob);
        } catch (RuntimeException exception) {
            retryJobQueue.push(deliveryJob);
            deliveryJobStore.save(deliveryJob);
        }
    }

    @Override
    public void close() {
        stop();
    }
}
