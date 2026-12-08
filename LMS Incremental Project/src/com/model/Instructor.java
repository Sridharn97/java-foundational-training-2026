package com.model;

public class Instructor {
    private int id;
    private String name;
    private double salary;
    private User user;
    private Contact contact;
    private Address address;

    public Instructor() {
    }

    public Instructor(Address address, Contact contact, int id, String name, User user, double salary) {
        this.address = address;
        this.contact = contact;
        this.id = id;
        this.name = name;
        this.user = user;
        this.salary = salary;
    }

       public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public Contact getContact() {
        return contact;
    }

    public void setContact(Contact contact) {
        this.contact = contact;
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

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public String toString() {
        return "Instructor{" +
                "address=" + address +
                ", id=" + id +
                ", name='" + name + '\'' +
                ", salary=" + salary +
                ", user=" + user +
                ", contact=" + contact +
                '}';
    }
}
