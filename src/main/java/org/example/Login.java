package org.example;

import java.sql.PreparedStatement;
import java .sql.*;
import java .util.*;
public class Login {
    public User loginUser(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            System.out.println("Username and password cannot be empty.");
            return null;
        }
        String sql="select user_id,username,created_at from users where username=? and password=?";
        try(Connection conn=DBConnection.getConnection();
        PreparedStatement ps=conn.prepareStatement(sql) ){
            ps.setString(1,username.trim());
            ps.setString(2,password);
            ResultSet rs =ps.executeQuery();
            if(rs.next()){
                User loginuser=new User();
                loginuser.setUserId(rs.getInt("user_id"));
                loginuser.setUsername(rs.getString("username"));
                loginuser.setCreatedAt(rs.getTimestamp("created_at"));
                return loginuser;


            }

        }catch(SQLException e){
            System.out.println("Login error "+e.getMessage());
        }
        return null;


    }
}