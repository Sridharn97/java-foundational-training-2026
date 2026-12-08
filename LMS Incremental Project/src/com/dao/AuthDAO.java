package com.dao;

import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.model.Learner;

public interface AuthDAO {
    Role login(String username,String password) throws InvalidCredentialsException;
    void signup(Learner learner);
}
