package com.dao.impl;

import com.dao.AuthDAO;
import com.enums.Role;
import com.exception.InvalidCredentials;
import com.repository.AuthRepository;

public class AuthDAOImpl implements AuthDAO {
    AuthRepository authRepository=new AuthRepository();
    @Override
    public Role login(String username, String password) throws InvalidCredentials {
        return authRepository.login(username, password);
    }
}

