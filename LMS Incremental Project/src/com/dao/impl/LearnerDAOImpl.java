package com.dao.impl;

import com.dao.LearnerDAO;
import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;
import com.dto.EnrollCourseDTO;
import com.dto.LearnerCourseDto;
import com.exception.InvalidInputException;
import com.repository.AdminRepository;
import com.repository.LearnerRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LearnerDAOImpl  implements LearnerDAO {
    AdminRepository adminRepository = new AdminRepository();

    @Override
    public Map<String, List<CourseDto>> viewCoursesByInstructorV1() {
        List<CourseDto> listCourses = adminRepository.getCourseInfo();

        return listCourses.stream()
                .collect(Collectors.groupingBy(CourseDto::instructorName));
    }

    @Override
    public List<LearnerCourseDto> viewEnrolledCourses(String username) {
        return LearnerRepository.viewenrolledCourses(username);
    }

    @Override
    public List<CourseInstructorStatDto> viewCoursesByInstructorV2() {
        List<CourseInstructorStatDto> list =  adminRepository.getCourseInstructorStat();
        return list;
    }

    @Override
    public List<CourseDto> veiwAllCourses() {
        return adminRepository.getCourseInfo();
    }

    @Override
    public EnrollCourseDTO enrollInCourse(String username, int courseId, double amountPaid, String coupon) {
        List<CourseDto> course = adminRepository.getCourseInfo().stream()
                .filter(c -> c.courseId() == courseId).toList();

        if (course.isEmpty()) {
            throw new InvalidInputException("Course id " + courseId + " does not exist");
        }
        double fee = course.get(0).fee();
        if (amountPaid <= 0 || amountPaid > fee) {
            throw new InvalidInputException("Amount paid must be more than 0 and at most the course fee of " + fee);
        }
        String cleanCoupon = (coupon == null || coupon.isBlank() || coupon.equalsIgnoreCase("NONE"))
                ? null : coupon;
        double discount = fee - amountPaid;
        if (discount > 0 && cleanCoupon == null) {
            throw new InvalidInputException("Pay the full fee of " + fee + " or enter a coupon code to get a discount");
        }
        int learnerId = LearnerRepository.getLearnerIdByUsername(username);
        List<EnrollCourseDTO> list = LearnerRepository.enrollCourse(learnerId, courseId, amountPaid, cleanCoupon);
        return list.get(0);
    }
}
