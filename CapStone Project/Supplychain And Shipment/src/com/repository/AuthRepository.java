package com.repository;

import com.enums.Role;
import com.exception.InvalidCredentials;
import com.model.User;
import com.utility.DBConnection;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Types;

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
}
