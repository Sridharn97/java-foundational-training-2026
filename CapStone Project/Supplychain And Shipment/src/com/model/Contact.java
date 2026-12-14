package com.model;

public class Contact {
    private int id;
    private String phone;
    private String email;

    public Contact() {
    }

    public Contact(int id, String email, String phone) {
        this.id = id;
        this.email = email;
        this.phone = phone;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "Contact{" +
                "email='" + email + '\'' +
                ", id=" + id +
                ", phone='" + phone + '\'' +
                '}';
    }
}
