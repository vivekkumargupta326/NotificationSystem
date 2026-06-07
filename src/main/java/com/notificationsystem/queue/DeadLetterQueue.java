package com.notificationsystem.queue;

import com.notificationsystem.model.DeliveryJob;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class DeadLetterQueue {

    private final int maxRetries;
    private final Queue<DeliveryJob> failedJobs = new ConcurrentLinkedQueue<>();

    public DeadLetterQueue(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public boolean push(DeliveryJob deliveryJob) {
        if (deliveryJob.getRetryAttemptCount() <= maxRetries) {
            return false;
        }

        return failedJobs.offer(deliveryJob);
    }

    public DeliveryJob poll() {
        return failedJobs.poll();
    }

    public int size() {
        return failedJobs.size();
    }
}
