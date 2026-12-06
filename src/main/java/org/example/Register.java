package org.example;

import java.sql.PreparedStatement;
import java .util.*;
import java .sql.*;

public class Register {
    public boolean Usernameistaken(String username){
        String sql="select user_id from users where username = ?";
        try(Connection conn =DBConnection.getConnection();
        PreparedStatement ps=conn.prepareStatement(sql)){
            ps.setString(1,username);
            ResultSet rs= ps.executeQuery();
            return rs.next();
        }catch(SQLException e){
            System.out.println("Error checking username "+e.getMessage());
            return true;
        }
    }
    public boolean registeruser(String username,String password){
        if(username==null||username.trim().isEmpty()||password==null||password.trim().isEmpty()){
            System.out.println("uername and password cannot be empty");
            return false;
        }
        if(Usernameistaken(username.trim())){
            System.out.println("Username "+username+ "is alredy taken ");
            return false;
        }
        String sql="Insert into users(username,password) values(?,?)";
        try(Connection conn =DBConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql)
        ){
            ps.setString(1,username.trim());
            ps.setString(2,password);
            return  ps.executeUpdate()>0;
        }catch(SQLException e){
            System.out.println("Registration failed");
            return false;

        }
    }
}
