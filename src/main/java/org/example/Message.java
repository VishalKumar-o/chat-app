package org.example;
import java .util.*;
import java .sql.*;
public class Message {
    public List<String> getFriendsList(int currentUserId) {
        List<String> friends = new ArrayList<>();
        String sql = "SELECT u.user_id, u.username FROM friends f JOIN users u ON (u.user_id = f.user1_id OR u.user_id = f.user2_id) " +
                "WHERE (f.user1_id = ? OR f.user2_id = ?) AND u.user_id != ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentUserId);
            ps.setInt(2, currentUserId);
            ps.setInt(3, currentUserId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                friends.add(rs.getInt("user_id") + ":" + rs.getString("username"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching friends list: " + e.getMessage());
        }
        return friends;
    }

    public boolean sendMessage(int senderId, int receiverId, String content) {
        if (content == null || content.trim().isEmpty()) {
            System.out.println("Message cannot be empty.");
            return false;
        }

        String sql = "INSERT INTO messages (sender_id, receiver_id, content) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);
            ps.setString(3, content.trim());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error sending message: " + e.getMessage());
            return false;
        }
    }

    public List<String> getChatHistory(int userId1, int userId2) {
        List<String> chatHistory = new ArrayList<>();
        String sql = "SELECT u.username, m.content, m.sent_at " +
                "FROM messages m " +
                "JOIN users u ON m.sender_id = u.user_id " +
                "WHERE (m.sender_id = ? AND m.receiver_id = ?) " +
                "   OR (m.sender_id = ? AND m.receiver_id = ?) " +
                "ORDER BY m.sent_at ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId1);
            ps.setInt(2, userId2);
            ps.setInt(3, userId2);
            ps.setInt(4, userId1);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String senderName = rs.getString("username");
                String text = rs.getString("content");
                Timestamp time = rs.getTimestamp("sent_at");
                chatHistory.add("[" + time + "] " + senderName + ": " + text);
            }
        } catch (SQLException e) {
            System.out.println("Error loading chat history: " + e.getMessage());
        }
        return chatHistory;
    }
}
