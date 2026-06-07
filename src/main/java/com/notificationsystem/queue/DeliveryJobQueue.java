package com.notificationsystem.queue;

import com.notificationsystem.model.DeliveryJob;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class DeliveryJobQueue {

    private final Queue<DeliveryJob> deliveryJobs = new ConcurrentLinkedQueue<>();

    public void push(DeliveryJob deliveryJob) {
        deliveryJobs.offer(deliveryJob);
    }

    public DeliveryJob poll() {
        return deliveryJobs.poll();
    }

    public int size() {
        return deliveryJobs.size();
    }
}
