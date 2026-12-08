package com.dao.impl;

import com.dao.AuthDAO;
import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.model.Learner;
import com.repository.AuthRepository;

import java.sql.SQLException;

public class AuthDAOImpl implements AuthDAO {
    AuthRepository authRepository=new AuthRepository();
    @Override
    public Role login(String username, String password) throws InvalidCredentialsException {
             Role role=authRepository.login(username,password);
             return role;
    }
    public void signup(Learner learner){
        try{
            authRepository.signUp(learner);
        } catch (SQLException e) {
            IO.println("Problem in signing up, contact admin");
        }
    }

}
