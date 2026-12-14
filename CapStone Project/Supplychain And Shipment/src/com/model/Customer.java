package com.model;

public class Customer {
    private int id;
    private String name;
    private User user;
    private Contact contact;
    private Address address;

    public Customer() {
    }

    public Customer(int id, String name, User user, Contact contact, Address address) {
        this.id = id;
        this.name = name;
        this.user = user;
        this.contact = contact;
        this.address = address;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Contact getContact() {
        return contact;
    }

    public void setContact(Contact contact) {
        this.contact = contact;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", name='" + name + "'" +
                ", user=" + user +
                ", contact=" + contact +
                ", address=" + address +
                '}';
    }
}
