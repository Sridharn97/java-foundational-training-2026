package com.dao;

import com.dto.CourseDto;

import java.util.List;

public interface InstructorDAO {
    List<CourseDto> viewMyCourses(String username);

    void updateProfile(String username, String email, String contact);
}
