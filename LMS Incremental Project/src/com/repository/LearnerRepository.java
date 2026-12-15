package com.repository;

import com.dto.EnrollCourseDTO;
import com.dto.LearnerCourseDto;
import com.exception.InvalidInputException;
import com.utility.DBConnection;

import java.sql.*;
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
    public static int getLearnerIdByUsername(String username) {
        String sql = """
                select l.id
                from learner l
                join user u on l.user_id = u.id
                where u.username = ?""";
        try(Connection con = DBConnection.dbConnect()){
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, username);
            ResultSet rst = pst.executeQuery();
            if (rst.next()) {
                return rst.getInt("id");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        throw new InvalidInputException("No learner found for user " + username);
    }

    public static List<EnrollCourseDTO> enrollCourse(int learnerId, int courseId, double amountPaid, String coupon) {
        List<EnrollCourseDTO> enrollCourseDTO = new ArrayList<>();
        try (Connection con = DBConnection.dbConnect()) {
            CallableStatement cst = con.prepareCall("{CALL enroll(?, ?, ?, ?)}");
            cst.setInt(1, learnerId);
            cst.setInt(2, courseId);
            cst.setDouble(3, amountPaid);
            if (coupon == null) {
                cst.setNull(4, Types.VARCHAR);
            } else {
                cst.setString(4, coupon);
            }
            cst.execute();

            String sql = """
                select lc.learner_id as learner_id,
                lc.course_id as course_id,
                c.name as course_name,
                lc.amount_paid as amount_paid,
                lc.coupon as coupon,
                lc.discount as discount,
                c.fee as fee
                from learner_course lc
                JOIN course c ON lc.course_id = c.id
                where lc.learner_id = ? AND lc.course_id = ?""";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, learnerId);
            stmt.setInt(2, courseId);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                enrollCourseDTO.add(new EnrollCourseDTO(
                        rst.getInt("learner_id"),
                        rst.getInt("course_id"),
                        rst.getString("course_name"),
                        rst.getDouble("amount_paid"),
                        rst.getString("coupon"),
                        rst.getDouble("discount"),
                        rst.getDouble("fee")
                ));
            }
        } catch (SQLException e) {
            if ("45000".equals(e.getSQLState())) {
                throw new InvalidInputException(e.getMessage());
            }
            throw new RuntimeException(e);
        }
        return enrollCourseDTO;
    }
}