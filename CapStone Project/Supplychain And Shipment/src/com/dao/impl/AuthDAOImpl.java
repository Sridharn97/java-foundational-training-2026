package com.dao.impl;

import com.dao.AuthDAO;
import com.enums.Role;
import com.exception.InvalidCredentials;
import com.model.Customer;
import com.repository.AuthRepository;

import java.sql.SQLException;

public class AuthDAOImpl implements AuthDAO {
    AuthRepository authRepository=new AuthRepository();
    @Override
    public Role login(String username, String password) throws InvalidCredentials {
        return authRepository.login(username, password);
    }

    @Override
    public void signup(Customer customer) {

            authRepository.signup(customer);


    }
}

