package com.dao.impl;

import com.dao.LearnerDAO;
import com.dto.CourseDto;
import com.dto.LearnerCourseDto;
import com.repository.AdminRepository;
import com.repository.LearnerRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LearnerDAOImpl  implements LearnerDAO {
    AdminRepository adminRepository = new AdminRepository();

    @Override
    public Map<String, List<CourseDto>> viewCoursesByInstructorV1() {
        List<CourseDto> listCourses = adminRepository.getCourseInfo();

        return listCourses.stream()
                .collect(Collectors.groupingBy(CourseDto::instructorName));
    }

    @Override
    public List<LearnerCourseDto> viewEnrolledCourses(String username) {
        return LearnerRepository.viewenrolledCourses(username);
    }
}
