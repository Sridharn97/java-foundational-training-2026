package com.controller;

import com.dao.AuthDAO;
import com.dao.impl.AuthDAOImpl;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.dto.ReviewDTO;
import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.model.Contact;
import com.model.Course;
import com.model.Learner;
import com.model.User;

import java.lang.classfile.instruction.SwitchCase;
import java.util.List;
import java.util.Scanner;

public class AuthController {
    AuthDAO authDao=new AuthDAOImpl();
    Scanner sc=new Scanner(System.in);
    AdminController adminController=new AdminController();
    LearnerController learnerController=new LearnerController();
    InstructorController instructorController=new InstructorController();
    public void displayMenu(){
        IO.println("---------------------------");
        IO.println("1 to Login");
        IO.println("2 to SignUp");
        IO.println("0 to Exit");
        IO.println("---------------------------");
    }
    public void login(){
        IO.println("UserName: ");
        String username=sc.next();
        IO.println("Password");
        String password=sc.next();
        try{
            Role role=authDao.login(username,password);
            IO.println("Welcome: "+username+"Role:  "+role);
             switch (role){
                 case Role.LEARNER -> {
                     learnerController.process(username);
                 }
                 case Role.INSTRUCTOR -> {
                      instructorController.process(username);
                 }
                 case Role.ADMIN -> {
                     while(true){
                         adminController.displayMenu();
                         int input=sc.nextInt();
                         sc.nextLine();
                         if(input==0){
                             break;
                         }
                         switch (input){
                             case 1->{
                                 adminController.instructorSignUp();
                                 break;
                             }
                             case 2->{
                                   List<CourseDto> lst=adminController.getCoursesInfo();
                                   for(CourseDto l:lst){
                                       IO.println(l);
                                   }
                                   break;
                             }
                             case 3->{
                                 List<LearnerDto> list =  adminController.getLearnerInfo();
                                 for(LearnerDto lst:list){
                                     IO.println(lst);
                                 }
                                 break;
                             }
                             case 4->{
                                 List<InstructorDto> list=adminController.getInstructorInfo();
                                 for(InstructorDto lst:list){
                                     IO.println(lst);
                                 }
                                 break;
                             }
                             case 5->{
                                 List<CourseDto> list = adminController.getCourseInfoByDepartment();
                                 list.forEach(System.out :: println);
                             }
                             case 6->{
                                 List<CourseDto> list = adminController.getCoursesInfoBySorting();
                                 list.forEach(System.out :: println);
                             }
                             case 7->{
                                 adminController.addCourse();
                             }
                             case 8->{
                                 adminController.deleteLearner();
                             }
                             case 9->{
                                 List<ReviewDTO> reviews = adminController.getReviewForProduct();
                                 reviews.forEach(System.out :: println);
                             }

                         }
                     }
                 }


             }

        } catch (InvalidCredentialsException e) {
            IO.println(e.getMessage());
        }
    }
    public void signup(){
        IO.println("Enter name: ");
        String name = sc.nextLine();
        IO.println("Enter username: ");
        String username = sc.nextLine();
        IO.println("Enter password: ");
        String password = sc.nextLine();
        IO.println("Enter primary contact: ");
        String phone = sc.nextLine();
        IO.println("Enter main email: ");
        String email = sc.nextLine();
        User user = new User(username,password,Role.LEARNER,true);
        Contact contact = new Contact();
        contact.setprimaryContact(phone);
        contact.setPrimaryemail(email);
        Learner learner = new Learner();
        learner.setName(name);
        learner.setUser(user);
        learner.setContact(contact);
        authDao.signup(learner);
    }




}
