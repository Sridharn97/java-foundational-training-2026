package com.dao.customer;

import com.dao.CustomerDAO;
import com.dto.OrderDTO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class CustomerWithMocking {

    @Mock
    private CustomerDAO customerDAO;

    @Test
    public void getMyOrders() {
        List<OrderDTO> fakeOrders = List.of(
                new OrderDTO(6, "glass", true, 4.0, LocalDateTime.of(2026, 12, 24, 10, 31), 6, "IN_TRANSIT", 200.0),
                new OrderDTO(2, "Books", false, 8.0, LocalDateTime.of(2026, 12, 17, 19, 26), 2, "DELIVERED", 250.0),
                new OrderDTO(1, "Laptop", true, 3.0, LocalDateTime.of(2026, 12, 16, 19, 26), 1, "CREATED", 150.0)
        );

        // Tell Mockito what to return instead of querying the DB
        Mockito.when(customerDAO.getMyOrders(1)).thenReturn(fakeOrders);

        List<OrderDTO> orders = customerDAO.getMyOrders(1);

        Assertions.assertEquals(3, orders.size());
        Assertions.assertEquals("glass", orders.get(0).itemName());
        Assertions.assertEquals("Books", orders.get(1).itemName());
        Assertions.assertEquals("Laptop", orders.get(2).itemName());


        Mockito.verify(customerDAO, Mockito.times(1)).getMyOrders(1);
    }
}