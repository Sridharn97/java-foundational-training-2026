package com.dao;

import com.enums.Role;
import com.exception.InvalidCredentials;

public interface AuthDAO {
    Role login(String username,String password) throws InvalidCredentials;
}
