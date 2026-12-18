package com.controller;

import com.dao.AdminDAO;
import com.dao.impl.AdminDAOImpl;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.dto.ReviewDTO;
import com.enums.Role;
import com.exception.InvalidInputException;
import com.model.Address;
import com.model.Contact;
import com.model.Instructor;
import com.model.User;

import java.sql.SQLException;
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
        IO.println("5 to view Course info by department");
        IO.println("6 to view course info with sorting options");
        IO.println("7 to Add Courses");
        IO.println("8 to delete a learner");
        //Getting Review For Product
        IO.println("9.Getting Review For Product");
        IO.println("0 to Exit");
        IO.println("---------------------------");
    }

    public void instructorSignUp() {
        IO.println("Enter Instructor name: ");
        String name = sc.nextLine();
        IO.println("Enter Instructor username: ");
        String username = sc.nextLine();
        IO.println("Enter Instructor password: ");
        String password = sc.nextLine();
        IO.println("Enter Instructor primary contact: ");
        String phone = sc.nextLine();
        IO.println("Enter Instructor main email: ");
        String email = sc.nextLine();
        IO.println("Enter Instructor Salary: ");
        double salary = Double.parseDouble(sc.nextLine());
        IO.println("Enter Instructor city: ");
        String city = sc.nextLine();
        IO.println("Enter Instructor state: ");
        String state = sc.nextLine();
        IO.println("Enter Instructor pincode: ");
        String pincode = sc.nextLine();
        User user = new User(username,password, Role.INSTRUCTOR,true);
        Contact contact = new Contact();
        contact.setprimaryContact(phone);
        contact.setPrimaryemail(email);
        Address address = new Address();
        address.setCity(city);
        address.setState(state);
        address.setPincode(pincode);
        Instructor instructor = new Instructor();
        instructor.setName(name);
        instructor.setUser(user);
        instructor.setSalary(salary);
        instructor.setContact(contact);
        instructor.setAddress(address);
        adminDAO.signup(instructor);
        IO.println("Instructor onboarded successfully");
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
    public List<CourseDto> getCourseInfoByDepartment(){return adminDAO.getCoursesInfoByDepartment();}
    public List<CourseDto> getCoursesInfoBySorting(){return adminDAO.getCoursesInfoBySorting();}
    public void addCourse() {
        List<InstructorDto> instructors = adminDAO.getInstructorsInfo();
        instructors.forEach(i -> IO.println(i.id() + " - " + i.name()));
        try {
            IO.println("Enter course name: ");
            String name = sc.nextLine();
            IO.println("Enter course fee: ");
            double fee = Double.parseDouble(sc.nextLine());
            IO.println("Enter instructor id (from the list above): ");
            int instructorId = Integer.parseInt(sc.nextLine());
            IO.println("Enter department name: ");
            String department = sc.nextLine();
            adminDAO.addCourse(name, fee, instructorId, department);
            IO.println("Course added successfully");
        } catch (NumberFormatException e) {
            IO.println("Fee and instructor id must be numbers");
        } catch (InvalidInputException e) {
            IO.println(e.getMessage());
        }
    }
    public void deleteLearner() {
        List<LearnerDto> learners = adminDAO.getLearnersInfo();
        IO.println("Available learners:");
        learners.forEach(System.out::println);
        IO.println("Enter learner id to delete: ");
        int learnerId = sc.nextInt();
        adminDAO.deleteLearner(learnerId);
        IO.println("Learner deleted successfully");

    }

    //3.Getting Review For Particular Product using Product id
    public List<ReviewDTO> getReviewForProduct() {
        IO.println("Enter the Product id: ");
        int productId = Integer.parseInt(sc.nextLine());
        return adminDAO.getReviewForProduct(productId);
    }



}
