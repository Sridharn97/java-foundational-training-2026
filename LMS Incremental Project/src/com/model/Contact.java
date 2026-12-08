package com.model;

public class Contact {
    private int id;
    private String primaryContact;
    private String primaryemail;

    public Contact() {
    }

    public Contact(int id, String primaryemail, String primaryContact) {
        this.id = id;
        this.primaryemail = primaryemail;
        this.primaryContact = primaryContact;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getprimaryContact() {
        return primaryContact;
    }

    public void setprimaryContact(String primaryContact) {
        this.primaryContact = primaryContact;
    }

    public String getPrimaryemail() {
        return primaryemail;
    }

    public void setPrimaryemail(String primaryemail) {
        this.primaryemail = primaryemail;
    }

    @Override
    public String toString() {
        return "Contact{" +
                "id=" + id +
                ", primaryemail='" + primaryemail + '\'' +
                ", secondaryemail='" + primaryContact + '\'' +
                '}';
    }
}
