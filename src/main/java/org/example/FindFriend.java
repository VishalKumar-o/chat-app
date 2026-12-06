package org.example;
import java.util.*;
import java .sql.*;
public class FindFriend {
    private final Scanner sc = new Scanner(System.in);
    private final SendFriendRequest sendFriendRequest = new SendFriendRequest();

    public void execute(User currentUser) {
        System.out.print("Enter username to search: ");
        String searchName = sc.nextLine();

        if (searchName == null || searchName.trim().isEmpty()) {
            System.out.println("Username cannot be empty.");
            return;
        }

        String sql = "SELECT user_id, username FROM users WHERE username = ? AND user_id != ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) return;
            ps.setString(1, searchName.trim());
            ps.setInt(2, currentUser.getUserId());

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                System.out.println("User '" + searchName + "' not found.");
                return;
            }

            int foundId = rs.getInt("user_id");
            String foundUsername = rs.getString("username");

            System.out.println("User found: " + foundUsername + " (ID: " + foundId + ")");
            System.out.print("Send friend request to " + foundUsername + "? (yes/no): ");
            String ans = sc.nextLine();

            if (ans.equalsIgnoreCase("yes") || ans.equalsIgnoreCase("y")) {
                if (sendFriendRequest.sendRequest(currentUser.getUserId(), foundId)) {
                    System.out.println("Friend request sent to " + foundUsername + "!");
                }
            } else {
                System.out.println("Request cancelled.");
            }

        } catch (SQLException e) {
            System.out.println("Error searching user: " + e.getMessage());
        }
    }
}
