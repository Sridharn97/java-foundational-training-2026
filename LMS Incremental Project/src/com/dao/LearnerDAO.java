package com.dao;

import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;
import com.dto.EnrollCourseDTO;
import com.dto.LearnerCourseDto;

import java.util.List;
import java.util.Map;

public interface LearnerDAO {
    Map<String, List<CourseDto>> viewCoursesByInstructorV1();
    List<LearnerCourseDto> viewEnrolledCourses(String username);

    List<CourseInstructorStatDto> viewCoursesByInstructorV2();

    List<CourseDto> veiwAllCourses();

    EnrollCourseDTO enrollInCourse(String username, int courseId, double amount, String coupon);
}
