package com.model;

public class Orders {
    private int id;
    private String itemName;
    private boolean fragile;
    private double weight;
    private int customerId;
    private Contact receiver;
    private Address deliveryAddress;

    public Orders() {
    }

    public Orders(int id, String itemName, boolean fragile, double weight, int customerId, Contact receiver, Address deliveryAddress) {
        this.id = id;
        this.itemName = itemName;
        this.fragile = fragile;
        this.weight = weight;
        this.customerId = customerId;
        this.receiver = receiver;
        this.deliveryAddress = deliveryAddress;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public boolean isFragile() {
        return fragile;
    }

    public void setFragile(boolean fragile) {
        this.fragile = fragile;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public Contact getReceiver() {
        return receiver;
    }

    public void setReceiver(Contact receiver) {
        this.receiver = receiver;
    }

    public Address getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(Address deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    @Override
    public String toString() {
        return "Orders{" +
                "id=" + id +
                ", itemName='" + itemName + "'" +
                ", fragile=" + fragile +
                ", weight=" + weight +
                ", customerId=" + customerId +
                ", receiver=" + receiver +
                ", deliveryAddress=" + deliveryAddress +
                '}';
    }
}

