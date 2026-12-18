package com.repository;

import com.dto.*;
import com.exception.InvalidInputException;
import com.model.*;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminRepository {

    public void signup(Instructor instructor) throws  SQLException{
        Connection con=DBConnection.dbConnect();
        try{
            con.setAutoCommit(false);
            String sql="insert into user(username,password, role, is_active) " +
                    "values (?, ?, ?, ?)";
            PreparedStatement pstmt=con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            User user=instructor.getUser();
            pstmt.setString(1,user.getUsername());
            pstmt.setString(2,user.getPassword());
            pstmt.setString(3,user.getRole().toString());
            pstmt.setBoolean(4,user.isActive());
            pstmt.executeUpdate();
            ResultSet rst = pstmt.getGeneratedKeys();
            rst.next();
            long userId = rst.getInt(1);
            sql = "insert into contact(primary_contact, main_email) " +
                    "values (?, ?)";
            pstmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            Contact contact = instructor.getContact();
            pstmt.setString(1, contact.getprimaryContact());
            pstmt.setString(2,contact.getPrimaryemail());

            pstmt.executeUpdate(); // this is used for insert, update and delete op
            rst = pstmt.getGeneratedKeys();
            rst.next();
            long contactId = rst.getInt(1);
            sql = "insert into address(city,state,pincode) values(?,?,?)";

            pstmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

            Address address = instructor.getAddress();

            pstmt.setString(1, address.getCity());
            pstmt.setString(2, address.getState());
            pstmt.setString(3, address.getPincode());

            pstmt.executeUpdate();

            rst = pstmt.getGeneratedKeys();
            rst.next();
            long addressId = rst.getLong(1);
            sql = "insert into instructor(name,salary,contact_id,user_id,address_id) values(?,?,?,?,?)";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, instructor.getName());
            pstmt.setDouble(2, instructor.getSalary());
            pstmt.setLong(3, contactId);
            pstmt.setLong(4, userId);
            pstmt.setLong(5, addressId);
            pstmt.executeUpdate();
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw new RuntimeException(e.getMessage());
        }

    }
   //To Get Courses
    public List<CourseDto> getCourseInfo() {
        List<CourseDto> list = new ArrayList<>();
        try(Connection con = DBConnection.dbConnect()){
            String sql = """ 
                    select c.id as course_id,
                    c.name as course_name,
                    c.fee,
                    i.name as instructor_name,
                    d.name as department_name
                    from course c
                    JOIN instructor i ON c.instructor_id = i.id
                    JOIN department d ON c.department_id = d.id 
                    """;

            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();
            while(rst.next()){
                CourseDto dto = new CourseDto(
                        rst.getInt("course_id"),
                        rst.getString("course_name"),
                        rst.getDouble("fee"),
                        rst.getString("instructor_name"),
                        rst.getString("department_name")
                );
                list.add(dto);
            }
        }
        catch(SQLException e){
            System.out.println("Operation denied");
             e.printStackTrace();
        }
        return list;
    }
    //To Display all Learners
    public List<LearnerDto> getLearnersInfo(){
        List<LearnerDto> list = new ArrayList<>();
        try(Connection con = DBConnection.dbConnect()){
            String sql= """
                    select l.id as id,
                    l.name as name,
                    u.username as username,
                    c.main_email as email,
                    coalesce(a.city , 'Not Provided') as city
                    from learner l
                    LEFT JOIN user u ON l.user_id = u.id
                    LEFT JOIN contact c ON l.contact_id = c.id
                    LEFT JOIN address a ON l.address_id = a.id;
                    """;
            PreparedStatement stmt = con.prepareCall(sql);
            ResultSet rst =  stmt.executeQuery();
            while(rst.next()){
                LearnerDto dto = new LearnerDto(
                        rst.getInt("id"),
                        rst.getString("name"),
                        rst.getString("username"),
                        rst.getString("email"),
                        rst.getString("city")
                );
                list.add(dto);
            }
        }
        catch(SQLException e){
            System.out.println("Operation denied");
            e.printStackTrace();

        }
        return list;

    }
    public List<InstructorDto> getInstructorInfo(){
        List<InstructorDto> list=new ArrayList<>();

        try(Connection con = DBConnection.dbConnect()){
            String sql= """
                    select i.id as id,
                    i.name as name,
                    i.salary as salary,
                    u.username as username,
                    c.primary_contact as contact,
                    c.main_email as email,
                    coalesce(a.city , 'Not Provided') as city
                    from instructor i
                    LEFT JOIN user u ON i.user_id = u.id
                    LEFT JOIN contact c ON i.contact_id = c.id
                    LEFT JOIN address a ON i.address_id = a.id;
                    """;
            PreparedStatement stmt = con.prepareCall(sql);
            ResultSet rst =  stmt.executeQuery();
            while(rst.next()){
                InstructorDto dto = new InstructorDto(
                        rst.getInt("id"),
                        rst.getString("name"),
                        rst.getString("username"),
                        rst.getString("contact"),
                        rst.getString("email"),
                        rst.getDouble("salary"),
                        rst.getString("city")
                );
                list.add(dto);
            }
        }
        catch(SQLException e){
            System.out.println("Operation denied");
            e.printStackTrace();

        }
        return list;
    }

    public List<CourseInstructorStatDto> getCourseInstructorStat() {
        List<CourseInstructorStatDto> list = new ArrayList<>();

        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select i.name, count(c.id) as num_of_courses
                    from course c
                    JOIN instructor i ON c.instructor_id = i.id
                    group by i.name
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                CourseInstructorStatDto dto = new CourseInstructorStatDto(
                        rst.getString("name"),
                        rst.getInt("num_of_courses")
                );
                list.add(dto);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    //To Add Course
    public void addCourse(String name, double fee, int instructorId, String departmentName) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "select id from department where name = ?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, departmentName);
            ResultSet rst = stmt.executeQuery();
            if (!rst.next()) {
                throw new InvalidInputException("Department '" + departmentName + "' does not exist");
            }
            int departmentId = rst.getInt("id");

            sql = "select id from instructor where id = ?";
            stmt = con.prepareStatement(sql);
            stmt.setInt(1, instructorId);
            rst = stmt.executeQuery();
            if (!rst.next()) {
                throw new InvalidInputException("Instructor id " + instructorId + " does not exist");
            }

            sql = "insert into course(name, fee, instructor_id, department_id) values (?, ?, ?, ?)";
            stmt = con.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setDouble(2, fee);
            stmt.setInt(3, instructorId);
            stmt.setInt(4, departmentId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public List<ReviewDTO> getReviewforProduct(int productid) {

        // Creating List to Fetch Review For Product
        List<ReviewDTO> list = new ArrayList<>();

        // Connection with DB
        try (Connection con = DBConnection.dbConnect()) {

            // Fetching Review From Particular Product
            String sql = """
                SELECT r.id, r.review
                FROM Productreview r
                JOIN Product p ON r.product_id = p.id
                WHERE p.id = ?
                """;

            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, productid);

            ResultSet rst = pstmt.executeQuery();

            while (rst.next()) {

                ReviewDTO rdto = new ReviewDTO(
                        rst.getInt("id"),
                        rst.getString("review")
                );

                list.add(rdto);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return list;
    }


    public void deleteLearner(int learnerId) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "delete from learner_course where learner_id = ?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, learnerId);
            int rows = stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}