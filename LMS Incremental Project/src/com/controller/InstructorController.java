package com.controller;

import com.dao.InstructorDAO;
import com.dao.impl.InstructorDAOImpl;
import com.dto.CourseDto;

import java.util.List;
import java.util.Scanner;

public class InstructorController {
    Scanner sc=new Scanner(System.in);
    InstructorDAO instructorDAO=new InstructorDAOImpl();
    public void process(String username){
        while(true){
            IO.println("Instructor Dashboard");
            IO.println("1 My courses");
            IO.println("2 Edit My Profile");
            int input=sc.nextInt();
            if(input==0) break;
            switch (input){
                case 1 -> {
                    List<CourseDto> list = instructorDAO.viewMyCourses(username);
                    if (list.isEmpty()) {
                        IO.println("You are not teaching any courses yet.");
                    } else {
                        IO.println("Courses taught by " + username + ":");
                        list.forEach(System.out::println);
                    }
                }
                case 2 -> {
                    IO.println("Enter new email: ");
                    String email = sc.next();
                    IO.println("Enter new contact number: ");
                    String contact = sc.next();
                    instructorDAO.updateProfile(username,email,contact);
                    IO.println("Instructor Profile Updated Successfully");

                }
                default -> {IO.println("Invalid Input");}
            }
        }
    }



}
