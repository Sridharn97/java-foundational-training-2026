package com.dao.impl;

import com.dao.AdminDAO;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.model.Instructor;
import com.repository.AdminRepository;

import java.util.List;
import java.util.Scanner;

public class AdminDAOImpl implements AdminDAO {
    AdminRepository adminRepository = new AdminRepository();
    Scanner sc=new Scanner(System.in);

    public void signup(Instructor instructor) {
        try {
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

    public List<InstructorDto> getInstructorsInfo() {
        return adminRepository.getInstructorInfo();
    }

    @Override
//    public List<CourseDto> getCoursesInfoByDepartment() {
//        return List.of();
//    }

    public List<CourseDto> getCoursesInfoByDepartment() {
        List<CourseDto> list = adminRepository.getCourseInfo(); // this comes from DB
        // I want to show only department names from this list using stream's map op

        List<String> listDept =
                list.stream()    // convert List to stream
                        .map(c-> c.departmentName())
                        .distinct()
                        .toList();

        int count = 1;
        for(String dept : listDept){
            IO.println("Press " + count++ + " for " + dept);
        }
        int input = sc.nextInt();
        if(input < 1 || input > listDept.size()){
            IO.println("Invalid dept..");
            return List.of();
        }
        List<CourseDto> filteredList =
                list.stream()
                        .filter(dto -> dto.departmentName().equals(listDept.get(input-1)))
                        .toList();

        return filteredList;
    }
}