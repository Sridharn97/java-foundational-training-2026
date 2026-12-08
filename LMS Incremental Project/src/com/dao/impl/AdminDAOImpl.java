package com.dao.impl;

import com.dao.AdminDAO;
import com.dto.CourseDto;
import com.repository.AdminRepository;

import java.util.List;

public class AdminDAOImpl implements AdminDAO {
    AdminRepository adminRepository = new AdminRepository();

    @Override
    public List<CourseDto> getCoursesInfo() {
        return adminRepository.getCourseInfo();
    }
}
