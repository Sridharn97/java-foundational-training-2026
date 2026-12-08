package com.controller;

import com.dao.AdminDAO;
import com.dao.impl.AdminDAOImpl;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;

import java.util.List;
import java.util.Scanner;

public class AdminController {
          Scanner sc=new Scanner(System.in);
          AdminDAO adminDAO=new AdminDAOImpl();

    public void displayMenu(){
        IO.println("----------ADMIN------------");
        IO.println("1 to onboard instructor"); //-- u guys do it
        IO.println("2 to view course info");
        IO.println("3 to view learner info");
        IO.println("4 to view instructor info");
        IO.println("0 to Exit");
        IO.println("---------------------------");
    }

    public void instructorSignUp() {

    }
    public List<CourseDto> getCoursesInfo(){
              return adminDAO.getCoursesInfo();
    }
    public List<LearnerDto> getLearnerInfo(){
               return adminDAO.getLearnersInfo();
    }
    public List<InstructorDto> getInstructorInfo(){
                return adminDAO.getInstructorsInfo();
    }



}
