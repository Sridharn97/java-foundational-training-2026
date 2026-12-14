package com.model;

import com.enums.EventType;

public class ScanEvent {
    private int id;
    private EventType eventType;
    private int shipmentId;
    private int hubId;

    public ScanEvent() {
    }

    public ScanEvent(int id, EventType eventType, int shipmentId, int hubId) {
        this.id = id;
        this.eventType = eventType;
        this.shipmentId = shipmentId;
        this.hubId = hubId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public int getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(int shipmentId) {
        this.shipmentId = shipmentId;
    }

    public int getHubId() {
        return hubId;
    }

    public void setHubId(int hubId) {
        this.hubId = hubId;
    }

    @Override
    public String toString() {
        return "ScanEvent{" +
                "id=" + id +
                ", eventType=" + eventType +
                ", shipmentId=" + shipmentId +
                ", hubId=" + hubId +
                '}';
    }
}

