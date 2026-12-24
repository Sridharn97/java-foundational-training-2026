package com.Controller;

import com.dao.DispatcherDAO;
import com.dao.impl.DispatcherDAOImpl;

import java.util.Scanner;

public class DispatcherController {
    DispatcherDAO dispatcherDAO=new DispatcherDAOImpl();
    Scanner sc = new Scanner(System.in);
    public void displayMenu() {
        IO.println("----------DISPATCHER------------");
        IO.println("1 to view all shipments");
        IO.println("2 to view carriers");
        IO.println("3 to assign carrier to shipment");
        IO.println("4 to view overdue shipments");
        IO.println("5 to escalate overdue shipments");
        IO.println("6 to view open exceptions");
        IO.println("7 to resolve exception");
        IO.println("0 to Logout");
        IO.println("---------------------------");

    }
    public void process(String username) {
        while(true){
            displayMenu();
            int input=sc.nextInt();
            if(input==0){
                break;
            }
            switch (input){
                case 1 ->{
                     
                }
            }

        }
    }
}
