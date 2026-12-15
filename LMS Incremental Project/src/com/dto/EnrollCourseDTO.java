package com.dto;

public record EnrollCourseDTO(
        int learnerid,
        int courseid,
        String coursename,
        double amountpaid,
        String coupon,
        double discount,
        double fee
) {
}
