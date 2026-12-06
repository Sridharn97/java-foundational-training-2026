package com.Login.repository;

import com.Login.entity.User;
import com.Login.enums.Role;

public class UserRepository {

    public User[] getAllUsers(){
        User u1 = new User(1,"harry", "harry@123", Role.LEARNER, true);
        User u2 = new User(2,"ronald", "ronald@123", Role.LEARNER, false);
        User u3 = new User(3,"albus", "albus@123", Role.INSTRUCTOR, true);
        User[] usersArray = new User[]{u1,u2,u3};
        return usersArray;
    }

}