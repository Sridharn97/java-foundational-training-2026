package com.Controller;

import com.dao.AuthDAO;
import com.dao.impl.AuthDAOImpl;
import com.enums.Role;
import com.exception.InvalidCredentials;
import com.model.Address;
import com.model.Contact;
import com.model.Customer;
import com.model.User;

import java.util.Scanner;

public class AuthController {
    Scanner sc=new Scanner(System.in);
    AuthDAO authDAO=new AuthDAOImpl();
    CustomerController customerController=new CustomerController();
    DispatcherController dispatcherController=new DispatcherController();
    HubController hubController=new HubController();
    public void displayMenu() {
        IO.println("---------------------------");
        IO.println("1 to Login");
        IO.println("2 to SignUp");
        IO.println("0 to Exit");
        IO.println("---------------------------");
    }
    public void login() {
        IO.println("UserName: ");
        String username = sc.nextLine();
        IO.println("Password: ");
        String password = sc.nextLine();
        try {
            Role role = authDAO.login(username, password);
            IO.println("Welcome: " + username + " Role: " + role);
            switch (role) {
                case Role.CUSTOMER -> {customerController.process(username);}
                case Role.HUB_OPERATOR -> {hubController.process(username);}
                case Role.DISPATCHER -> {dispatcherController.process(username);}

            }
        } catch (InvalidCredentials e) {
            IO.println(e.getMessage());
        }
    }

    public void signup() {
        IO.println("Enter name: ");
        String name = sc.nextLine();
        IO.println("Enter username: ");
        String username = sc.nextLine();
        IO.println("Enter password: ");
        String password = sc.nextLine().trim();
        IO.println("Enter primary contact: ");
        String phone = sc.nextLine();
        IO.println("Enter main email: ");
        String email = sc.nextLine();
        IO.println("Enter address: ");
        String addressLine = sc.nextLine();
        IO.println("Enter city: ");
        String city = sc.nextLine();
        IO.println("Enter state: ");
        String state = sc.nextLine();
        IO.println("Enter pincode: ");
        String pincode = sc.nextLine();
        User user = new User(username,password,Role.CUSTOMER,true);
        Contact contact = new Contact();
        contact.setPhone(phone);
        contact.setEmail(email);
        Address address = new Address();
        address.setAddressLine(addressLine);
        address.setCity(city);
        address.setState(state);
        address.setPincode(pincode);
        Customer customer = new Customer();
        customer.setName(name);
        customer.setUser(user);
        customer.setContact(contact);
        customer.setAddress(address);
        try {
            authDAO.signup(customer);
            IO.println("Signed up successfully. You can log in now.");
        } catch (RuntimeException e) {
            IO.println("Problem in signing up: " + e.getMessage());
        }

    }
}
