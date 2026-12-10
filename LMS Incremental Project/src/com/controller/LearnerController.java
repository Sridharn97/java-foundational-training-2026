package com.controller;

import com.dao.LearnerDAO;
import com.dao.impl.LearnerDAOImpl;
import com.dto.CourseDto;
import com.dto.LearnerCourseDto;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class LearnerController {
    Scanner sc = new Scanner(System.in);
    LearnerDAO learnerDao = new LearnerDAOImpl();

    public void process(String username) {
        while (true) {
            IO.println("Learner Dashboard");
            IO.println("1 to see all enrolled courses");
            IO.println("2 to enroll in a course");
            IO.println("3. View Courses by Instructor");
            IO.println("0. Exit");
            int input = sc.nextInt();
            if (input == 0) break;

            switch (input) {
                case 1 -> {
                    List<LearnerCourseDto> list = learnerDao.viewEnrolledCourses(username);
                    if (list.isEmpty()) {
                        IO.println("No courses enrolled.");
                    } else {
                        IO.println("Courses enrolled by " + username + ":");
                        list.forEach(System.out::println);
                    }
                }
                case 2 -> {}
                case 3 -> {
                    Map<String, List<CourseDto>> map = learnerDao.viewCoursesByInstructorV1();
                    for (String key : map.keySet()) { // key is instructor_name
                        IO.println("Instructor: " + key.toUpperCase());
                        List<CourseDto> list = map.get(key);
                        IO.println("courses taught by instructor " + key);
                        list.forEach(System.out::println);
                    }
                }
                default -> {
                    IO.println("Invalid input");
                }
            }
        }
    }
}
