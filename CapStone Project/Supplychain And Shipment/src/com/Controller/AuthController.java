package com.Controller;

import com.dao.AuthDAO;
import com.dao.impl.AuthDAOImpl;
import com.enums.Role;
import com.exception.InvalidCredentials;
import com.model.User;

import java.util.Scanner;

public class AuthController {
    Scanner sc=new Scanner(System.in);
    AuthDAO authDAO=new AuthDAOImpl();
    public void displayMenu() {
        IO.println("---------------------------");
        IO.println("1 to Login");
        IO.println("2 to SignUp");
        IO.println("0 to Exit");
        IO.println("---------------------------");
    }
    public void login() {
        IO.println("UserName: ");
        String username = sc.nextLine().trim();
        IO.println("Password: ");
        String password = sc.nextLine().trim();
        try {
            Role role = authDAO.login(username, password);
            IO.println("Welcome: " + username + " Role: " + role);
            switch (role) {
                case Role.CUSTOMER -> {}
                case Role.HUBSTAFF -> {}
                case Role.ADMIN -> {}

            }
        } catch (InvalidCredentials e) {
            IO.println(e.getMessage());
        }
    }

}
