package com.repository;

import com.enums.Role;
import com.exception.InvalidCredentials;
import com.model.Customer;
import com.model.User;
import com.utility.DBConnection;

import java.sql.*;

public class AuthRepository {
    public Role login(String username, String password) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "{CALL login(?,?,?)}";
            CallableStatement callableStatement = con.prepareCall(sql);
            callableStatement.setString(1, username);
            callableStatement.setString(2, password);
            callableStatement.registerOutParameter(3, Types.VARCHAR);
            callableStatement.execute();
            String role = callableStatement.getString(3);
            return Role.valueOf(role);
        } catch (Exception e) {
            e.printStackTrace();
            throw new InvalidCredentials("Invalid Credentials");
        }
    }

    public void signup(Customer customer) {
        Connection con = DBConnection.dbConnect();
        try {
            con.setAutoCommit(false);

            String sql = "insert into User(user_name, password, role, isActive) values (?, ?, ?, ?)";
            PreparedStatement pstmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            User user = customer.getUser();
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getRole().toString());
            pstmt.setBoolean(4, user.isActive());
            pstmt.executeUpdate();
            ResultSet rst = pstmt.getGeneratedKeys();
            rst.next();
            int userId = rst.getInt(1);

            sql = "insert into Contact(phone, Email) values (?, ?)";
            pstmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, customer.getContact().getPhone());
            pstmt.setString(2, customer.getContact().getEmail());
            pstmt.executeUpdate();
            rst = pstmt.getGeneratedKeys();
            rst.next();
            int contactId = rst.getInt(1);

            sql = "insert into Address(Address, City, State, pincode) values (?, ?, ?, ?)";
            pstmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, customer.getAddress().getAddressLine());
            pstmt.setString(2, customer.getAddress().getCity());
            pstmt.setString(3, customer.getAddress().getState());
            pstmt.setString(4, customer.getAddress().getPincode());
            pstmt.executeUpdate();
            rst = pstmt.getGeneratedKeys();
            rst.next();
            int addressId = rst.getInt(1);

            sql = "insert into Customer(name, User_id, Contact_Contact_id, Address_Address_id) values (?, ?, ?, ?)";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, customer.getName());
            pstmt.setInt(2, userId);
            pstmt.setInt(3, contactId);
            pstmt.setInt(4, addressId);
            pstmt.executeUpdate();

            con.commit();
        } catch (SQLException e) {
            try { con.rollback(); } catch (SQLException ex) {}
            throw new RuntimeException(e);
        }
    }
}