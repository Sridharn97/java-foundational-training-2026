package com.dao;

import com.dto.OrderDTO;
import com.dto.OrderResultDTO;
import com.model.Customer;
import com.model.Orders;

import java.util.List;
import java.util.Map;

public interface CustomerDAO {
    Customer getCustomer(String username);

    double estimateCharge(double weight, boolean fragile);

    OrderResultDTO placeOrder(Orders order);

    List<OrderDTO> getMyOrders(int id);

    List<OrderDTO> getMyOrdersBySorting(int id);

    Map<String, List<OrderDTO>> getMyOrdersByStatus(int id);
}
