package com.repository;

import com.dto.LearnerCourseDto;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LearnerRepository {
    public static List<LearnerCourseDto> viewenrolledCourses(String username) {
        String sql = """
                select l.name as learner_name, c.name as enrolled_course, lc.date_of_enroll as enrolled_date
                from learner l
                join user u on l.user_id = u.id
                join learner_course lc on l.id = lc.learner_id
                join course c on lc.course_id = c.id
                where u.username = ?""";
        List<LearnerCourseDto> list = new ArrayList<>();
        try (Connection con = DBConnection.dbConnect()) {
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, username);
            ResultSet rst = pst.executeQuery();

            while (rst.next()) {
                LearnerCourseDto dto = new LearnerCourseDto(
                        rst.getString("learner_name"),
                        rst.getString("enrolled_course"),
                        rst.getTimestamp("enrolled_date").toLocalDateTime()
                );
                list.add(dto);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }
}