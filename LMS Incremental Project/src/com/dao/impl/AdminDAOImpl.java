package com.dao.impl;

import com.dao.AdminDAO;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.dto.ReviewDTO;
import com.model.Instructor;
import com.repository.AdminRepository;

import java.sql.SQLException;
import java.util.Comparator;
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

    public List<CourseDto> getCoursesInfoByDepartment() {
        List<CourseDto> list = adminRepository.getCourseInfo();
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
    public List<CourseDto> getCoursesInfoBySorting(){
        List<CourseDto> list=adminRepository.getCourseInfo();
        IO.println("1 for Sorting by fee ASC");
        IO.println("2 for Sorting by fee DESC");
        IO.println("3 for Sorting by natural order of Id");
        IO.println("4. for Sorting by course name");
        int input = sc.nextInt();
        switch(input){
            case 1->{
                IO.println("Sorting in Ascending Order");
                return list.stream()
//                        sorted(new CourseSortUtility()).toList()
                        .sorted((CourseDto c1,CourseDto c2)->{return (int)(c1.fee()-c2.fee());}).toList();

            }
            case 2->{
                IO.println("Sorting in Descending Order");
                return list.stream().sorted((CourseDto c1, CourseDto c2)->{return (int)(c2.fee()-c1.fee());}).toList();
            }
            case 3->{
                IO.println("Sorting by natural order of Id");
                return list.stream().sorted(Comparator.comparing(CourseDto::courseId)).toList();
            }
            case 4->{
                IO.println("Sorting by course name");
                return  list.stream()
                        .sorted((CourseDto c1, CourseDto c2) -> c1.courseName().compareToIgnoreCase(c2.courseName()))
                        .toList();
            }
            default ->{
                IO.println("invalid input..");
                return List.of();
            }

        }

    }

    @Override
    public void addCourse(String name, double fee, int instructorId, String departmentName) {
        adminRepository.addCourse(name, fee, instructorId, departmentName);
    }

    @Override
    public List<ReviewDTO> getReviewForProduct(int productId) {
        return adminRepository.getReviewforProduct(productId);
    }

    @Override
    public void deleteLearner(int learnerId) {
        adminRepository.deleteLearner(learnerId);
    }


}