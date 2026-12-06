package org.example;
import java.sql.*;
public class SendFriendRequest {
    public boolean sendRequest(int senderid ,int receiverid){
        if(senderid==receiverid){
            System.out.println(("You cannot send friend request to yourself"));
            return false;
        }
        if(areAlredyFriends(senderid,receiverid)){
            System.out.println("You are alredy friend with the user");
            return false;
        }
        if(haspendingRequest(senderid,receiverid)){
            System.out.println("A pending reuest alredy exist with user");
            return false;
        }
        String sql="insert into friend_request(sender_id,receiver_id,status) values (?,?,'PENDING') on duplicate key update status ='PENDING'";
        try(Connection conn =DBConnection.getConnection();
        PreparedStatement ps=conn.prepareStatement(sql)){
            ps.setInt(1,senderid);
            ps.setInt(2,receiverid);
            return ps.executeUpdate()>0;
        }catch (SQLException e) {
            System.out.println("Error sending friend request: " + e.getMessage());
            return false;
        }
    }
    public boolean areAlredyFriends(int userid1,int userid2){
        int u1=Math.min(userid1,userid2);
        int u2=Math.max(userid1,userid2);
        String sql="select friendship_id FROM friends WHERE user1_id = ? AND user2_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, u1);
            ps.setInt(2, u2);
            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            System.out.println("Error checking friendship: " + e.getMessage());
            return false;
        }


    }
    public boolean haspendingRequest(int userid1,int userid2){
        String sql = "select request_id FROM friend_request WHERE ((sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)) AND status = 'PENDING'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userid1);
            ps.setInt(2, userid2);
            ps.setInt(3, userid2);
            ps.setInt(4, userid1);
            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            System.out.println("Error checking pending request: " + e.getMessage());
            return false;
        }
    }
}
