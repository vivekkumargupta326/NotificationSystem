package com.notificationsystem.model;

import java.io.Serializable;
import java.time.Instant;

public class DeliveryJob implements Serializable {

    private static final long serialVersionUID = 1L;

    private String deliveryId;
    private String clientId;
    private String message;
    private int retryAttemptCount;
    private Instant nextRetryAt;
    private DeliveryStatus deliveryStatus;
    private Preferences notificationType;

    public String getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(String deliveryId) {
        this.deliveryId = deliveryId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getRetryAttemptCount() {
        return retryAttemptCount;
    }

    public void setRetryAttemptCount(int retryAttemptCount) {
        this.retryAttemptCount = retryAttemptCount;
    }

    public Instant getNextRetryAt() {
        return nextRetryAt;
    }

    public void setNextRetryAt(Instant nextRetryAt) {
        this.nextRetryAt = nextRetryAt;
    }

    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(DeliveryStatus deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public Preferences getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(Preferences notificationType) {
        this.notificationType = notificationType;
    }
}
