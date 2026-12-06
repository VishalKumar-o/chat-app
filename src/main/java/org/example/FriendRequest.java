package org.example;
import java .util.*;
import java .sql.*;
public class FriendRequest {
    public List<String> getIncomingRequests(int receiverId) {
        List<String> requests = new ArrayList<>();
        String sql = "SELECT fr.request_id, u.user_id, u.username FROM friend_request fr JOIN users u ON fr.sender_id = u.user_id " +
                "WHERE fr.receiver_id = ? AND fr.status = 'PENDING'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, receiverId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                requests.add(
                        rs.getInt("request_id") + ":" +
                                rs.getInt("user_id") + ":" +
                                rs.getString("username")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error fetching incoming requests: " + e.getMessage());
        }
        return requests;
    }

    public boolean acceptRequest(int requestId, int senderId, int receiverId) {
        String updateSql = "UPDATE friend_request SET status = 'ACCEPTED' WHERE request_id = ? AND receiver_id = ?";
        String insertFriendSql = "INSERT IGNORE INTO friends (user1_id, user2_id) VALUES (?, ?)";

        int u1 = Math.min(senderId, receiverId);
        int u2 = Math.max(senderId, receiverId);

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            conn.setAutoCommit(false);

            try (PreparedStatement psUpdate = conn.prepareStatement(updateSql);
                 PreparedStatement psInsert = conn.prepareStatement(insertFriendSql)) {

                psUpdate.setInt(1, requestId);
                psUpdate.setInt(2, receiverId);
                int rows = psUpdate.executeUpdate();

                if (rows > 0) {
                    psInsert.setInt(1, u1);
                    psInsert.setInt(2, u2);
                    psInsert.executeUpdate();
                    conn.commit();
                    return true;
                }
                conn.rollback();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error accepting request: " + e.getMessage());
        }
        return false;
    }

    public boolean rejectRequest(int requestId, int receiverId) {
        String sql = "UPDATE friend_request SET status = 'REJECTED' WHERE request_id = ? AND receiver_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) return false;
            ps.setInt(1, requestId);
            ps.setInt(2, receiverId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error rejecting request: " + e.getMessage());
            return false;
        }
    }

    public List<String> getSentRequestStatuses(int senderId) {
        List<String> statuses = new ArrayList<>();
        String sql = "SELECT u.username, fr.status FROM friend_request fr JOIN users u ON fr.receiver_id = u.user_id " +
                "WHERE fr.sender_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) return statuses;
            ps.setInt(1, senderId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                statuses.add(rs.getString("username") + " -> " + rs.getString("status"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching sent requests: " + e.getMessage());
        }
        return statuses;
    }
}
