package com.notificationsystem.worker;

import com.notificationsystem.model.DeliveryJob;
import com.notificationsystem.model.DeliveryStatus;
import com.notificationsystem.queue.DeliveryJobQueue;
import com.notificationsystem.queue.RetryJobQueue;

import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class RetryJobScheduler implements AutoCloseable {

    private static final long POLLING_INTERVAL_MILLIS = 100L;

    private final RetryJobQueue retryJobQueue;
    private final DeliveryJobQueue deliveryJobQueue;
    private final ScheduledExecutorService scheduler;
    private final AtomicBoolean started = new AtomicBoolean(false);

    public RetryJobScheduler(
            RetryJobQueue retryJobQueue,
            DeliveryJobQueue deliveryJobQueue
    ) {
        this.retryJobQueue = Objects.requireNonNull(
                retryJobQueue,
                "Retry job queue cannot be null"
        );
        this.deliveryJobQueue = Objects.requireNonNull(
                deliveryJobQueue,
                "Delivery job queue cannot be null"
        );
        this.scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "retry-job-scheduler");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void start() {
        if (!started.compareAndSet(false, true)) {
            return;
        }

        scheduler.scheduleAtFixedRate(
                this::moveReadyJobs,
                0,
                POLLING_INTERVAL_MILLIS,
                TimeUnit.MILLISECONDS
        );
    }

    public void stop() {
        scheduler.shutdown();
    }

    private void moveReadyJobs() {
        DeliveryJob deliveryJob;

        while ((deliveryJob = retryJobQueue.poll()) != null) {
            deliveryJob.setDeliveryStatus(DeliveryStatus.PENDING);
            deliveryJobQueue.push(deliveryJob);
        }
    }

    @Override
    public void close() {
        stop();
    }
}
