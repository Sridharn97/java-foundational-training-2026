package com.dao;

import com.dto.OrderDTO;
import com.dto.OrderResultDTO;
import com.model.Customer;
import com.model.Orders;

import java.util.List;

public interface CustomerDAO {
    Customer getCustomer(String username);

    double estimateCharge(double weight, boolean fragile);

    OrderResultDTO placeOrder(Orders order);

    List<OrderDTO> getMyOrders(int id);
}
