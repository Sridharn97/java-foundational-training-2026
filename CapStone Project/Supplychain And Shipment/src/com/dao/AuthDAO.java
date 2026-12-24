package com.dao;

import com.enums.Role;
import com.exception.InvalidCredentials;
import com.model.Customer;

public interface AuthDAO {
    Role login(String username,String password) throws InvalidCredentials;

    void signup(Customer customer);
}
