package com.dao.test;

import com.dao.AdminDAO;
import com.dao.impl.AdminDAOImpl;
import org.junit.jupiter.api.Assertions;

public class AdminDAOTestNoMocking {
    AdminDAO adminDAO=new AdminDAOImpl();
    public void getCoursesInfo(){
        Assertions.assertEquals(6,adminDAO.getCoursesInfo().size());
    }
}
