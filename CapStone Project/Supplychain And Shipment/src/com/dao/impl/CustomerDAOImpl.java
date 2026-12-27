package com.dao.impl;

import com.dao.CustomerDAO;
import com.dto.OrderDTO;
import com.dto.OrderResultDTO;
import com.dto.ScanEventDTO;
import com.dto.ShipmentDTO;
import com.model.Customer;
import com.model.Orders;
import com.repository.CustomerRepository;

import java.util.*;
import java.util.stream.Collectors;

public class CustomerDAOImpl implements CustomerDAO {
    Scanner sc=new Scanner(System.in);
    CustomerRepository customerRepository=new CustomerRepository();
    @Override
    public Customer getCustomer(String username) {
        return customerRepository.getCustomerByUsername(username);
    }

    @Override
    public double estimateCharge(double weight, boolean fragile) {
        return customerRepository.estimateCharge(weight, fragile);
    }

    @Override
    public OrderResultDTO placeOrder(Orders order) {
        return customerRepository.placeOrder(order);
    }

    @Override
    public List<OrderDTO> getMyOrders(int customerId) {
        return customerRepository.getMyOrders(customerId);
    }

    @Override
    public List<OrderDTO> getMyOrdersBySorting(int id) {
        List<OrderDTO> list = customerRepository.getMyOrders(id);
        while(true) {
            IO.println("1 for Sorting by charge ASC");
            IO.println("2 for Sorting by charge DESC");
            IO.println("3 for Sorting by weight");
            IO.println("4 for Sorting by item name");
            IO.println("5 for Sorting by natural order of order id");
            int input = sc.nextInt();
            if(input==0){
                break;
            }
            switch (input) {
                case 1 -> {
                    IO.println("Sorting in Ascending Order");
                    return list.stream()
                            .sorted((OrderDTO o1, OrderDTO o2) -> Double.compare(o1.charge(), o2.charge()))
                            .toList();
                }
                case 2 -> {
                    IO.println("Sorting in Descending Order");
                    return list.stream()
                            .sorted((OrderDTO o1, OrderDTO o2) -> Double.compare(o2.charge(), o1.charge()))
                            .toList();
                }
                case 3 -> {
                    IO.println("Sorting by weight");
                    return list.stream()
                            .sorted((OrderDTO o1, OrderDTO o2) -> Double.compare(o1.weight(), o2.weight()))
                            .toList();
                }
                case 4 -> {
                    IO.println("Sorting by item name");
                    return list.stream()
                            .sorted((OrderDTO o1, OrderDTO o2) -> o1.itemName().compareToIgnoreCase(o2.itemName()))
                            .toList();
                }
                case 5 -> {
                    IO.println("Sorting by natural order of order id");
                    return list.stream().sorted(Comparator.comparing(OrderDTO::orderId)).toList();
                }
                default -> {
                    IO.println("invalid input..");
                    return List.of();
                }

            }
        }
        return List.of();

    }

    @Override
    public Map<String, List<OrderDTO>> getMyOrdersByStatus(int id) {
        List<OrderDTO> list = customerRepository.getMyOrders(id);
        return list.stream()
                .collect(Collectors.groupingBy(OrderDTO::status, TreeMap::new, Collectors.toList()));
    }

    @Override
    public ShipmentDTO trackShipment(int shipmentid, int id) {
        return customerRepository.trackShipment(shipmentid, id);
    }

    @Override
    public List<ScanEventDTO> getScanHistory(int shipmentid, int id) {
        return customerRepository.getScanHistory(shipmentid, id);
    }
}

