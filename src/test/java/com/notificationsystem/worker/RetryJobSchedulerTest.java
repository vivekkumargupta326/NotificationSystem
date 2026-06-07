package com.notificationsystem.worker;

import com.notificationsystem.model.DeliveryJob;
import com.notificationsystem.model.DeliveryStatus;
import com.notificationsystem.queue.DeadLetterQueue;
import com.notificationsystem.queue.DeliveryJobQueue;
import com.notificationsystem.queue.RetryJobQueue;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RetryJobSchedulerTest {

    @Test
    void movesAllReadyRetryJobsToDeliveryQueue() throws InterruptedException {
        RetryJobQueue retryJobQueue = new RetryJobQueue(
                Duration.ZERO,
                new DeadLetterQueue(3)
        );
        DeliveryJobQueue deliveryJobQueue = new DeliveryJobQueue();
        DeliveryJob firstJob = new DeliveryJob();
        DeliveryJob secondJob = new DeliveryJob();
        retryJobQueue.push(firstJob);
        retryJobQueue.push(secondJob);

        try (RetryJobScheduler scheduler = new RetryJobScheduler(
                retryJobQueue,
                deliveryJobQueue
        )) {
            scheduler.start();

            assertTrue(waitUntil(() -> deliveryJobQueue.size() == 2));
        }

        assertEquals(0, retryJobQueue.size());
        assertSame(firstJob, deliveryJobQueue.poll());
        assertSame(secondJob, deliveryJobQueue.poll());
        assertEquals(DeliveryStatus.PENDING, firstJob.getDeliveryStatus());
        assertEquals(DeliveryStatus.PENDING, secondJob.getDeliveryStatus());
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
}
