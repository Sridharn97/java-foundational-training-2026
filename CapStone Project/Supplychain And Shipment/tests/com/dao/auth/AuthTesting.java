package com.dao.auth;

import com.dao.AuthDAO;
import com.dao.impl.AuthDAOImpl;
import com.enums.Role;
import com.exception.InvalidCredentials;
import com.model.Address;
import com.model.Contact;
import com.model.Customer;
import com.model.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

public class AuthTesting {
    AuthDAO authDAO=new AuthDAOImpl();

    @Test
    public void loginRoles(){
        Assertions.assertEquals(Role.CUSTOMER, authDAO.login("gill", "gill123"));
        Assertions.assertEquals(Role.DISPATCHER, authDAO.login("sachin", "sachin@123"));
    }

    @Test
    public void loginwithwrongcredentials(){
        Assertions.assertEquals("Invalid Credentials",
                Assertions.assertThrows(InvalidCredentials.class,
                                () -> authDAO.login("gill", "wrong"))
                        .getMessage());
        Assertions.assertEquals("Invalid Credentials",
                Assertions.assertThrows(InvalidCredentials.class,
                                () -> authDAO.login("sachin", "sachin123"))
                        .getMessage());
    }


    @Test
    public void signupWithExistingUsername() {
        User user = new User(0, "gill", "gill1234", Role.CUSTOMER, true);
        Contact contact = new Contact(0, "9111111111", "other@mail.com");
        Address address = new Address(0, "5 Park St", "Chennai", "Tamil Nadu", "600003");
        Customer customer = new Customer(0, "Another Gill", user, contact, address);

        RuntimeException ex = Assertions.assertThrows(
                RuntimeException.class,
                () -> authDAO.signup(customer)
        );

       }






}
