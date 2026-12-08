package com.dao;

import com.dto.CourseDto;
import com.dto.LearnerDto;

import java.util.List;

public interface AdminDAO {
    List<CourseDto> getCoursesInfo();
    List<LearnerDto> getLearnersInfo();
}
