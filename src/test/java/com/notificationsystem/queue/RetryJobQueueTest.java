package com.notificationsystem.queue;

import com.notificationsystem.model.DeliveryJob;
import com.notificationsystem.model.DeliveryStatus;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class RetryJobQueueTest {

    @Test
    void schedulesJobWhenRetryLimitHasNotBeenExceeded() {
        DeadLetterQueue deadLetterQueue = new DeadLetterQueue(2);
        RetryJobQueue retryJobQueue = new RetryJobQueue(
                Duration.ofMinutes(1),
                deadLetterQueue
        );
        DeliveryJob deliveryJob = new DeliveryJob();

        retryJobQueue.push(deliveryJob);

        assertEquals(1, deliveryJob.getRetryAttemptCount());
        assertEquals(DeliveryStatus.FAILED, deliveryJob.getDeliveryStatus());
        assertNotNull(deliveryJob.getNextRetryAt());
        assertEquals(1, retryJobQueue.size());
        assertEquals(0, deadLetterQueue.size());
        assertNull(retryJobQueue.poll());
    }

    @Test
    void routesJobToDeadLetterQueueWhenRetryLimitIsExceeded() {
        DeadLetterQueue deadLetterQueue = new DeadLetterQueue(2);
        RetryJobQueue retryJobQueue = new RetryJobQueue(Duration.ZERO, deadLetterQueue);
        DeliveryJob deliveryJob = new DeliveryJob();
        deliveryJob.setRetryAttemptCount(2);

        retryJobQueue.push(deliveryJob);

        assertEquals(3, deliveryJob.getRetryAttemptCount());
        assertNull(deliveryJob.getNextRetryAt());
        assertEquals(0, retryJobQueue.size());
        assertEquals(1, deadLetterQueue.size());
        assertSame(deliveryJob, deadLetterQueue.poll());
    }
}
