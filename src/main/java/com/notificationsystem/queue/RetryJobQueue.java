package com.notificationsystem.queue;

import com.notificationsystem.model.DeliveryJob;
import com.notificationsystem.model.DeliveryStatus;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.Queue;
import java.util.concurrent.PriorityBlockingQueue;

public class RetryJobQueue {

    private final Duration retryDelay;
    private final DeadLetterQueue deadLetterQueue;
    private final Queue<DeliveryJob> retryJobs = new PriorityBlockingQueue<>(
            11,
            Comparator.comparing(DeliveryJob::getNextRetryAt)
    );

    public RetryJobQueue(Duration retryDelay, DeadLetterQueue deadLetterQueue) {
        this.retryDelay = retryDelay;
        this.deadLetterQueue = deadLetterQueue;
    }

    public void push(DeliveryJob deliveryJob) {
        deliveryJob.setRetryAttemptCount(deliveryJob.getRetryAttemptCount() + 1);
        deliveryJob.setDeliveryStatus(DeliveryStatus.FAILED);

        if (deadLetterQueue.push(deliveryJob)) {
            deliveryJob.setNextRetryAt(null);
            return;
        }

        deliveryJob.setNextRetryAt(Instant.now().plus(retryDelay));
        retryJobs.offer(deliveryJob);
    }

    public synchronized DeliveryJob poll() {
        DeliveryJob nextJob = retryJobs.peek();

        if (nextJob == null || nextJob.getNextRetryAt().isAfter(Instant.now())) {
            return null;
        }

        return retryJobs.poll();
    }

    public int size() {
        return retryJobs.size();
    }
}
