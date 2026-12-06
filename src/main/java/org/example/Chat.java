package org.example;
import  java.util.*;
import java .sql.*;
public class Chat {
    Scanner sc = new Scanner(System.in);
    Message message = new Message();

    public void execute(User currentUser) {
        List<String> friends = message.getFriendsList(currentUser.getUserId());

        if (friends.isEmpty()) {
            System.out.println("\nYou don't have any friends yet. Send or accept a friend request first!");
            return;
        }

        System.out.println("\n--- YOUR FRIENDS ---");
        for (String friend : friends) {
            String[] parts = friend.split(":");
            System.out.println("ID: " + parts[0] + " | Username: " + parts[1]);
        }

        System.out.print("Enter Friend ID to chat with (or 0 to go back): ");
        int friendId;
        try {
            friendId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
            return;
        }

        if (friendId == 0) return;

        String friendName = null;
        for (String friend : friends) {
            String[] parts = friend.split(":");
            if (Integer.parseInt(parts[0]) == friendId) {
                friendName = parts[1];
                break;
            }
        }

        if (friendName == null) {
            System.out.println("That user is not in your friends list.");
            return;
        }

        // Open chat session
        boolean chatting = true;
        while (chatting) {
            System.out.println("\n=== CHAT WITH " + friendName.toUpperCase() + " ===");
            List<String> history = message.getChatHistory(currentUser.getUserId(), friendId);

            if (history.isEmpty()) {
                System.out.println("(No messages yet. Say hi!)");
            } else {
                for (String msg : history) {
                    System.out.println(msg);
                }
            }

            System.out.print("\nType a message (or 'exit' to leave chat, 'refresh' to reload): ");
            String input = sc.nextLine();

            switch (input.trim().toLowerCase()) {
                case "exit":
                    chatting = false;
                    break;

                case "refresh":
                    break;

                default:
                    if (!input.trim().isEmpty()) {
                        message.sendMessage(currentUser.getUserId(), friendId, input);
                    }
                    break;
            }
        }
    }
}
