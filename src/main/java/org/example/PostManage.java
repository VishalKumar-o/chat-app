package org.example;
import java .util.*;
import java.sql.*;
public class PostManage {
    Scanner scanner = new Scanner(System.in);
    Post post = new Post();

    public void execute(User currentUser) {
        System.out.println("\n--- POSTS & FEED ---");
        System.out.println("1. Create a New Post");
        System.out.println("2. View Feed");
        System.out.println("3. Like a Post");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                System.out.print("Write your post: ");
                String content = scanner.nextLine();
                if (post.createPost(currentUser.getUserId(), content)) {
                    System.out.println("Post published!");
                }
                break;

            case "2":
                List<String> feed = post.getFeed(currentUser.getUserId());
                if (feed.isEmpty()) {
                    System.out.println("No posts yet. Be the first to post!");
                } else {
                    System.out.println("\n=== FEED ===");
                    for (String postItem : feed) {
                        System.out.println(postItem);
                    }
                }
                break;

            case "3":
                System.out.print("Enter Post ID to like: ");
                int postId;
                try {
                    postId = Integer.parseInt(scanner.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid Post ID.");
                    return;
                }

                if (post.likePost(postId, currentUser.getUserId())) {
                    System.out.println("Post #" + postId + " liked!");
                }
                break;

            default:
                System.out.println("Invalid option.");
                break;
        }
    }
}
