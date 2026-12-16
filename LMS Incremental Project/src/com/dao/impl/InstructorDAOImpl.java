package com.dao.impl;

import com.dao.InstructorDAO;
import com.dto.CourseDto;
import com.repository.InstructorRepository;

import java.util.List;

public class InstructorDAOImpl implements InstructorDAO {
    InstructorRepository instructorRepository=new InstructorRepository();
    @Override
    public List<CourseDto> viewMyCourses(String username) {
        return instructorRepository.viewMyCourses(username);
    }

    @Override
    public void updateProfile(String username, String email, String contact) {
        instructorRepository.updateProfile(username,email,contact);
    }
}
