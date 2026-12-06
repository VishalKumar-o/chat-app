package org.example;
import java.util.*;

public class UserDashboard {
    Scanner sc = new Scanner(System.in);
    User currentUser;
    FindFriend findFriendAction = new FindFriend();
    ManageRequest manageRequest = new ManageRequest();
    Chat chat = new Chat();
    PostManage postManage = new PostManage();

    public UserDashboard(User currentUser) {
        this.currentUser = currentUser;
    }

    public void showMenu() {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n=== DASHBOARD (" + currentUser.getUsername() + ") ===");
            System.out.println("1. Find Friend & Send Request");
            System.out.println("2. Friend Requests (Accept / Reject / Status)");
            System.out.println("3. Friends & Direct Chat");
            System.out.println("4. Posts & Feed");
            System.out.println("5. Logout");
            System.out.print("Choose an option: ");

            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    findFriendAction.execute(currentUser);
                    break;

                case "2":
                    manageRequest.execute(currentUser);
                    break;

                case "3":
                    chat.execute(currentUser);
                    break;

                case "4":
                    postManage.execute(currentUser);
                    break;

                case "5":
                    System.out.println("Logged out successfully.");
                    loggedIn = false;
                    break;

                default:
                    System.out.println("Invalid option. Try again.");
                    break;
            }
        }
    }
}
