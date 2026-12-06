package org.example;
import java .util.*;
public class ManageRequest {
    Scanner sc = new Scanner(System.in);
    FriendRequest requestService = new FriendRequest();

    public void execute(User currentUser) {
        System.out.println("\n--- FRIEND REQUESTS ---");
        System.out.println("1. View & Respond to Incoming Requests");
        System.out.println("2. View Sent Request Statuses");
        System.out.print("Choose an option: ");

        String choice = sc.nextLine();

        switch (choice) {
            case "1":
                List<String> incoming = requestService.getIncomingRequests(currentUser.getUserId());
                if (incoming.isEmpty()) {
                    System.out.println("No pending friend requests.");
                    return;
                }
                for (int i = 0; i < incoming.size(); i++) {
                    String[] parts = incoming.get(i).split(":");
                    System.out.println((i + 1) + ". From: " + parts[2] + " (Request ID: " + parts[0] + ")");
                }

                System.out.print("Enter Request ID to respond (or 0 to go back): ");
                int reqId;
                try {
                    reqId = Integer.parseInt(sc.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number.");
                    return;
                }

                if (reqId == 0) return;

                int senderId = -1;
                String senderName = "";
                for (String item : incoming) {
                    String[] parts = item.split(":");
                    if (Integer.parseInt(parts[0]) == reqId) {
                        senderId = Integer.parseInt(parts[1]);
                        senderName = parts[2];
                        break;
                    }
                }

                if (senderId == -1) {
                    System.out.println("Invalid Request ID.");
                    return;
                }

                System.out.print("Type 'accept' or 'reject': ");
                String action = sc.nextLine().trim().toLowerCase();

                switch (action) {
                    case "accept":
                        if (requestService.acceptRequest(reqId, senderId, currentUser.getUserId())) {
                            System.out.println("Request Accepted! You and " + senderName + " are now friends.");
                        }
                        break;

                    case "reject":
                        if (requestService.rejectRequest(reqId, currentUser.getUserId())) {
                            System.out.println("Request rejected.");
                        }
                        break;

                    default:
                        System.out.println("Invalid choice.");
                        break;
                }
                break;

            case "2":
                List<String> sent = requestService.getSentRequestStatuses(currentUser.getUserId());
                if (sent.isEmpty()) {
                    System.out.println("You haven't sent any friend requests.");
                } else {
                    System.out.println("\nSent Requests:");
                    for (String status : sent) {
                        System.out.println("- " + status);
                    }
                }
                break;

            default:
                System.out.println("Invalid option.");
                break;
        }
    }
}
