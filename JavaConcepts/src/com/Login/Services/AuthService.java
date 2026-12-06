package com.Login.Services;

import com.Login.entity.User;
import com.Login.repository.UserRepository;

public class AuthService {
     UserRepository userRepository = new UserRepository();

    public boolean processLogin(String username, String password) {
        User[] users =  userRepository.getAllUsers();
        for(User user : users){
            if(user.getUsername().equals(username)  && user.getPassword().equals(password))
                return true;
        }
        return false;
    }
}