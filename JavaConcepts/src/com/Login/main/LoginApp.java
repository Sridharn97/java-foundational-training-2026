package com.Login.main;

import com.Login.Services.AuthService;

import java.util.Scanner;

public class LoginApp {
    void main(){
        Scanner sc = new Scanner(System.in);
        AuthService authService = new AuthService();
        while(true){
            IO.println("1. to Login");
            IO.println("2. to SignUp as Learner");
            IO.println("3. to Reset password");
            IO.println("0. to exit");
            int input = sc.nextInt();
            if(input == 0){  // exit scenario
                System.out.println("Exiting....");
                System.out.println("Good Bye");
                break; // this break terminate while
            }
            switch(input){
                case 1 -> {
                    IO.println("Enter username:");
                    String username = sc.next();
                    IO.println("Enter password:");
                    String password = sc.next();
                    boolean isValid = authService.processLogin(username,password);
                    if(isValid){
                        IO.println("Welcome " + username);
                        break;
                    }
                    else{
                        IO.println("Invalid credentails... try again");
                        break;
                    }
                }
                case 2 -> {
                    IO.println("sign up comes here ");
                    break;
                }
                case 3 -> {
                    IO.println("Password reset comes here ");
                    break;
                }
                default -> {
                    IO.println("Invalid option, try again");

                }
            }
        }

        sc.close();
    }
}