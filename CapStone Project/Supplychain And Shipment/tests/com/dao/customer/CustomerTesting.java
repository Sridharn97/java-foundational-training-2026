package com.dao.customer;

import com.dao.CustomerDAO;
import com.dao.impl.CustomerDAOImpl;
import com.dto.OrderDTO;
import com.model.Customer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class CustomerTesting {
    CustomerDAO customerDAO=new CustomerDAOImpl();

    @Test
    public void getCustomer() {
        Customer customer = customerDAO.getCustomer("gill");

        Assertions.assertEquals(1, customer.getId());
        Assertions.assertEquals("Shubman Gill", customer.getName());
    }

    @Test
    public void  validWeights() {
        Assertions.assertEquals(50.0, customerDAO.estimateCharge(1, false));
        Assertions.assertEquals(120.0, customerDAO.estimateCharge(3, false));
        Assertions.assertEquals(150.0, customerDAO.estimateCharge(3, true));
        Assertions.assertEquals(625.0, customerDAO.estimateCharge(12, true));
    }

    @Test
    public void estimateCharge_invalidWeight() {
        double weight = 100.0;
        boolean fragile = false;

        Assertions.assertEquals(
                "Weight exceeds the maximum supported slab",
                Assertions.assertThrows(RuntimeException.class,
                                () -> customerDAO.estimateCharge(weight, fragile))
                        .getMessage()
        );
    }
    @Test
    public void estimateCharge() {
        Assertions.assertEquals("Weight exceeds the maximum supported slab",
                Assertions.assertThrows(RuntimeException.class,
                                () -> customerDAO.estimateCharge(100, false))
                        .getMessage());    }

    //In this Case Unit Testing Fails
    @Test
    public void getMyOrders() {
        List<OrderDTO> orders = customerDAO.getMyOrders(1);

        Assertions.assertEquals(3, orders.size());
        Assertions.assertEquals("glass", orders.get(0).itemName());
        Assertions.assertEquals("Books", orders.get(1).itemName());
        Assertions.assertEquals("Laptop", orders.get(2).itemName());
    }

    @Test
    public void getMyOrdersByStatus() {
        Map<String, List<OrderDTO>> map = customerDAO.getMyOrdersByStatus(1);

        Assertions.assertEquals(List.of("DELIVERED", "IN_TRANSIT"), List.copyOf(map.keySet()));
        Assertions.assertEquals("Laptop", map.get("DELIVERED").get(0).itemName());
    }
}
