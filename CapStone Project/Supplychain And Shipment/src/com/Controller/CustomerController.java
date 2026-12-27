package com.Controller;

import com.dao.CustomerDAO;
import com.dao.impl.CustomerDAOImpl;
import com.dto.OrderDTO;
import com.dto.OrderResultDTO;
import com.dto.ScanEventDTO;
import com.model.Address;
import com.model.Contact;
import com.model.Customer;
import com.model.Orders;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class CustomerController {
    Scanner sc = new Scanner(System.in);
    CustomerDAO customerDAO = new CustomerDAOImpl();
    public void displayMenu() {
        IO.println("---------CUSTOMER----------");
        IO.println("1 to place order");
        IO.println("2 to view my orders");
        IO.println("3 to track shipment");
        IO.println("4 to view my orders with sorting options");
        IO.println("5 to view my orders grouped by status");
        IO.println("0 to Logout");
        IO.println("---------------------------");
    }

    public void process(String username) {
        Customer customer = customerDAO.getCustomer(username);
        while(true) {
            displayMenu();
            int input = sc.nextInt();
            if (input == 0) {
                break;
            }
            switch(input){
                case 1-> placeorder(customer);
                case 2->{
                    List<OrderDTO> orders = customerDAO.getMyOrders(customer.getId());
                    orders.forEach(IO::println);
                }
                case 3->{
                    IO.println("Enter shipment id: ");
                    int shipmentid=sc.nextInt();
                    IO.println(customerDAO.trackShipment(shipmentid, customer.getId()));
                    List<ScanEventDTO> scans=customerDAO.getScanHistory(shipmentid, customer.getId());
                    if (scans.isEmpty()) {
                        IO.println("No Scans For this Order");
                    }
                    scans.forEach(IO::println);
                }
                case 4->{
                    List<OrderDTO> orders=customerDAO.getMyOrdersBySorting(customer.getId());
                    orders.forEach(IO::println);
                }
                case 5->{
                    Map<String,List<OrderDTO>> map=customerDAO.getMyOrdersByStatus(customer.getId());
                    if (map.isEmpty()) {
                        IO.println("No orders yet.");
                        return;
                    }
                    for (String key : map.keySet()) {
                        IO.println("Status: " + key);
                        map.get(key).forEach(IO::println);
                    }
                }
            }
        }


        
    }

    private void placeorder(Customer customer) {
        IO.println("Enter item name: ");
        String item=sc.next();
        IO.println("Is it fragile? (y/n): ");
        boolean fragile = sc.next().trim().equalsIgnoreCase("y");
        IO.println("Enter weight in whole kg: ");
        double weight=sc.nextDouble();
        IO.println("Estimated charge: Rs. " + customerDAO.estimateCharge(weight, fragile));
        IO.println("-- Receiver details --");
        Contact receiver = new Contact();
        IO.println("Enter receiver phone : ");
        receiver.setPhone(sc.next().trim());
        IO.println("Enter receiver email: ");
        receiver.setEmail(sc.next().trim());
        Address address = new Address();
        IO.println("Enter delivery address: ");
        address.setAddressLine(sc.next().trim());
        IO.println("Enter city: ");
        address.setCity(sc.next().trim());
        IO.println("Enter state: ");
        address.setState(sc.next().trim());
        IO.println("Enter pincode: ");
        address.setPincode(sc.next().trim());
        Orders order = new Orders();
        order.setCustomerId(customer.getId());
        order.setItemName(item);
        order.setFragile(fragile);
        order.setWeight(weight);
        order.setReceiver(receiver);
        order.setDeliveryAddress(address);

        OrderResultDTO result = customerDAO.placeOrder(order);
        IO.println("Order placed: " + result);

    }
}
