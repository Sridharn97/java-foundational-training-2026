package com.Controller;

import com.dao.HubDAO;
import com.dao.impl.HubDAOImpl;

import java.util.Scanner;

public class HubController {
    Scanner sc=new Scanner(System.in);
    HubDAO hubDAO=new HubDAOImpl();
    public void displayMenu() {
        IO.println("-------HUB OPERATOR--------");
        IO.println("1 to record scan");
        IO.println("2 to view shipment scan history");
        IO.println("3 to report exception");
        IO.println("4 to view shipments not yet delivered");
        IO.println("0 to Logout");
        IO.println("---------------------------");
    }

    public void process(String username) {
        while (true){
            displayMenu();
            int input=sc.nextInt();
            if(input==0){
                break;
            }
            switch (input){
                case 1->{
                    
                }
            }
        }
    }
}
