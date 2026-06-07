package com.notificationsystem.store;

import com.notificationsystem.model.DeliveryJob;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DeliveryJobStore {

    private final Map<String, DeliveryJob> deliveryJobs = new ConcurrentHashMap<>();

    public void save(DeliveryJob deliveryJob) {
        deliveryJobs.put(deliveryJob.getDeliveryId(), deliveryJob);
    }

    public DeliveryJob getByJobId(String jobId) {
        return deliveryJobs.get(jobId);
    }

    public Collection<DeliveryJob> getAll() {
        return deliveryJobs.values();
    }

    public DeliveryJob remove(String jobId) {
        return deliveryJobs.remove(jobId);
    }
}
