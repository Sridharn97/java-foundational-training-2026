package com.Controller;

import com.dao.DispatcherDAO;
import com.dao.impl.DispatcherDAOImpl;
import com.dto.CarrierDTO;
import com.dto.ExceptionCaseDTO;
import com.dto.ShipmentDTO;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class DispatcherController {
    DispatcherDAO dispatcherDAO=new DispatcherDAOImpl();
    Scanner sc = new Scanner(System.in);
    public void displayMenu() {
        IO.println("----------DISPATCHER------------");
        IO.println("1 to view shipments with sorting options");
        IO.println("2 to view shipments grouped by status");
        IO.println("3 to assign carrier to shipment");
        IO.println("4 to view overdue shipments");
        IO.println("5 to view open exceptions");
        IO.println("6 to resolve exception");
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
                    List<ShipmentDTO> shipments = dispatcherDAO.getShipmentsBySorting();
                    shipments.forEach(IO::println);
                }
                case 2->{
                    Map<String, List<ShipmentDTO>> map = dispatcherDAO.getShipmentsByStatus();
                    for (String key : map.keySet()) {
                        IO.println("Status: " + key);
                        map.get(key).forEach(IO::println);
                    }

                }
                case 3->{
                    IO.println("Enter shipment id: ");
                    int shipmentId =sc.nextInt();
                    IO.println("Enter carrier id: ");
                    int carrierId =sc.nextInt();
                    dispatcherDAO.assignCarrier(shipmentId, carrierId);
                    IO.println("Carrier assigned");
                }
                case 4->{
                     List<ShipmentDTO> shipment=dispatcherDAO.getOverdueShipments();
                     shipment.forEach(IO::println);
                }
                case 5->{
                      List<ExceptionCaseDTO> exceptioncase=dispatcherDAO.getopenexceptions();
                      exceptioncase.forEach(IO::println);
                }
                case 6->{
                    IO.println("Enter case id: ");
                    int caseid=sc.nextInt();
                    dispatcherDAO.resolveExceeption(caseid);
                    IO.println("Case Resolved");
                }

            }

        }
    }
}
