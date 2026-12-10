package com.dto;

import java.time.LocalDateTime;

public record LearnerCourseDto (
        String learnerName,
        String enrolledCourse,
        LocalDateTime enrolledDate
){}
