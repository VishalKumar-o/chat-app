package org.example;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Register register = new Register();
        Login login = new Login();
        User currentuser = null;
        boolean running = true;

        while (running) {
            if (currentuser == null) {
                System.out.println("\n=== CHAT APP ===");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Choose an option: \n");

                String choice = sc.nextLine();

                switch (choice) {
                    case "1":
                        System.out.print("Enter new username: ");
                        String regUser = sc.nextLine();
                        System.out.print("Enter new password: ");
                        String regPass = sc.nextLine();
                        if (register.registeruser(regUser, regPass)) {
                            System.out.println("Registration successful! Now you can login.");
                        }
                        break;

                    case "2":
                        System.out.print("Enter username: ");
                        String logUser = sc.nextLine();
                        System.out.print("Enter password: ");
                        String logPass = sc.nextLine();
                        currentuser = login.loginUser(logUser, logPass);
                        if (currentuser != null) {
                            System.out.println("Login successful! Welcome, " + currentuser.getUsername());
                            UserDashboard dashboard = new UserDashboard(currentuser);
                            dashboard.showMenu();
                            currentuser = null;
                        } else {
                            System.out.println("Invalid username or password.");
                        }
                        break;

                    case "3":
                        System.out.println("Exiting...");
                        running = false;
                        break;

                    default:
                        System.out.println("Invalid option. Try again.");
                        break;
                }
            }
        }
        sc.close();
    }
}