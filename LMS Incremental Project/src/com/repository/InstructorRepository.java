package com.repository;

import com.dto.CourseDto;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstructorRepository {
    public List<CourseDto> viewMyCourses(String username) {
        List<CourseDto> list = new ArrayList<>();
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select c.id as course_id,
                    c.name as course_name,
                    c.fee,
                    i.name as instructor_name,
                    d.name as department_name
                    from course c
                    JOIN instructor i ON c.instructor_id = i.id
                    JOIN department d ON c.department_id = d.id
                    JOIN user u ON i.user_id = u.id
                    where u.username = ?""";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                CourseDto dto = new CourseDto(
                        rst.getInt("course_id"),
                        rst.getString("course_name"),
                        rst.getDouble("fee"),
                        rst.getString("instructor_name"),
                        rst.getString("department_name")
                );
                list.add(dto);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }
}