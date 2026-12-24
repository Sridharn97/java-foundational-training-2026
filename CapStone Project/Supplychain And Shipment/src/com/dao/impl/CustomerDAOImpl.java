package com.dao.impl;

import com.dao.CustomerDAO;
import com.dto.OrderDTO;
import com.dto.OrderResultDTO;
import com.model.Customer;
import com.model.Orders;
import com.repository.CustomerRepository;

import java.util.List;

public class CustomerDAOImpl implements CustomerDAO {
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
}

