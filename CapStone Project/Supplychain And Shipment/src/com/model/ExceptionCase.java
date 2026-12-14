package com.model;

public class ExceptionCase {
    private int id;
    private int shipmentId;
    private String reason;

    public ExceptionCase() {
    }

    public ExceptionCase(int id, int shipmentId, String reason) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.reason = reason;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(int shipmentId) {
        this.shipmentId = shipmentId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    @Override
    public String toString() {
        return "ExceptionCase{" +
                "id=" + id +
                ", shipmentId=" + shipmentId +
                ", reason='" + reason + "'" +
                '}';
    }
}

