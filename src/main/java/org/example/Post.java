package org.example;
import java .util.*;
import java.sql.*;
public class Post {
    public boolean createPost(int userId, String content) {
        if (content == null || content.trim().isEmpty()) {
            System.out.println("Post content cannot be empty.");
            return false;
        }

        String sql = "INSERT INTO posts (user_id, content) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) return false;
            ps.setInt(1, userId);
            ps.setString(2, content.trim());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error creating post: " + e.getMessage());
            return false;
        }
    }

    public List<String> getFeed(int currentUserId) {
        List<String> feed = new ArrayList<>();
        String sql = "SELECT p.post_id, u.username, p.content, p.created_at, COUNT(pl.like_id) AS like_count " +
                "FROM posts p " +
                "JOIN users u ON p.user_id = u.user_id " +
                "LEFT JOIN post_likes pl ON p.post_id = pl.post_id " +
                "WHERE p.user_id = ? " +
                "   OR p.user_id IN (" +
                "       SELECT CASE WHEN user1_id = ? THEN user2_id ELSE user1_id END " +
                "       FROM friends WHERE user1_id = ? OR user2_id = ?" +
                "   ) " +
                "GROUP BY p.post_id, u.username, p.content, p.created_at " +
                "ORDER BY p.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, currentUserId);
            ps.setInt(2, currentUserId);
            ps.setInt(3, currentUserId);
            ps.setInt(4, currentUserId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int postId = rs.getInt("post_id");
                String author = rs.getString("username");
                String content = rs.getString("content");
                Timestamp time = rs.getTimestamp("created_at");
                int likes = rs.getInt("like_count");

                feed.add("[Post #" + postId + "] " + author + " (" + time + "): " + content + " | Likes: " + likes);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching feed: " + e.getMessage());
        }
        return feed;
    }

    public boolean likePost(int postId, int userId) {
        String sql = "INSERT IGNORE INTO post_likes (post_id, user_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) return false;
            ps.setInt(1, postId);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();
            if (rows == 0) {
                System.out.println("You already liked this post (or Post ID does not exist).");
                return false;
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Error liking post: " + e.getMessage());
            return false;
        }
    }
}
