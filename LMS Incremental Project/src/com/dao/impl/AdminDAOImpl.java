package com.dao.impl;

import com.dao.AdminDAO;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.model.Instructor;
import com.repository.AdminRepository;

import java.util.List;

public class AdminDAOImpl implements AdminDAO {
    AdminRepository adminRepository = new AdminRepository();

    public void signup(Instructor instructor){
        try{
            adminRepository.signup(instructor);
        } catch (Exception e) {
            IO.println("Problem in signing up, contact admin");
        }
    }


    @Override
    public List<CourseDto> getCoursesInfo() {
        return adminRepository.getCourseInfo();
    }

    @Override
    public List<LearnerDto> getLearnersInfo() {
        return adminRepository.getLearnersInfo();
    }
    public List<InstructorDto> getInstructorsInfo(){
        return adminRepository.getInstructorInfo();
    }


}
