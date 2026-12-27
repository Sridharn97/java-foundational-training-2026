package com.Controller;

import com.dao.HubDAO;
import com.dao.impl.HubDAOImpl;
import com.dto.ActiveShipmentsDTO;
import com.dto.ScanEventDTO;
import com.enums.EventType;
import com.model.ExceptionCase;
import com.model.ScanEvent;

import java.util.List;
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
                    ScanEvent scan = new ScanEvent();
                    IO.println("Enter shipment id: ");
                    int id=sc.nextInt();
                    scan.setShipmentId(id);
                    IO.println("Enter hub id: ");
                    int hubid=sc.nextInt();
                    scan.setHubId(hubid);
                    IO.println("Select event type:");
                    IO.println("1. PICKED_UP");
                    IO.println("2. ARRIVED_AT_HUB");
                    IO.println("3. DEPARTED_HUB");
                    IO.println("4. OUT_FOR_DELIVERY");
                    IO.println("5. DELIVERED");
                    IO.println("Choose event: ");
                    int choice = sc.nextInt();
                    EventType selectedEvent;
                    switch (choice) {
                        case 1 -> selectedEvent = EventType.PICKED_UP;
                        case 2 -> selectedEvent = EventType.ARRIVED_AT_HUB;
                        case 3 -> selectedEvent = EventType.DEPARTED_HUB;
                        case 4 -> selectedEvent = EventType.OUT_FOR_DELIVERY;
                        case 5 -> selectedEvent = EventType.DELIVERED;
                        default -> {
                            IO.println("Invalid event selection.");
                            return;
                        }
                    }
                    scan.setEventType(selectedEvent);
                    hubDAO.recordScan(scan);
                    IO.println("Scan recorded: " + selectedEvent);
                }
                case 2->{
                    IO.println("Enter Shipment ID: ");
                    int shipmentid=sc.nextInt();;
                    List<ScanEventDTO> scanevent=hubDAO.getScanHistory(shipmentid);
                    scanevent.forEach(IO::println);
                }
                case 3->{
                    ExceptionCase exceptionCase = new ExceptionCase();
                    IO.println("Enter shipment id: ");
                    int shipmentid=sc.nextInt();
                    sc.nextLine();
                    exceptionCase.setShipmentId(shipmentid);
                    IO.println("Enter reason : ");
                    String reason=sc.nextLine();
                    exceptionCase.setReason(reason);
                    IO.println("Exception case opened with id " + hubDAO.raiseException(exceptionCase));
                }
                case 4->{
                    List<ActiveShipmentsDTO> activeshipment= hubDAO.getActiveShipments();
                    activeshipment.forEach(IO::println);
                }
            }
        }
    }
}
