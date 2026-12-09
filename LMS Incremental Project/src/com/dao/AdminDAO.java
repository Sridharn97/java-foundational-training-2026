package com.dao;

import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.model.Instructor;

import java.util.List;

public interface AdminDAO {
    void signup(Instructor instructor);
    List<CourseDto> getCoursesInfo();
    List<LearnerDto> getLearnersInfo();
    List<InstructorDto> getInstructorsInfo();
    List<CourseDto> getCoursesInfoByDepartment();
    List<CourseDto> getCoursesInfoBySorting();
}
