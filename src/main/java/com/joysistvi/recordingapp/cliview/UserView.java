package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.service.UserService;
import java.util.List;
import java.util.Scanner;

public class UserView {
    private final UserService userService;
    private final Scanner scanner;

    public UserView(UserService userService, Scanner scanner) {
        this.userService = userService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            printUserMenu();
            int choice = promptForInt("Choose an option: ");

            switch (choice) {
                case 1 -> {
                    displayAllUsers();
                    pressEnterToContinue();
                }
                case 2 -> {
                    promptCreateUser();
                    pressEnterToContinue();
                }
                case 3 -> {
                    promptUpdateUser();
                    pressEnterToContinue();
                }
                case 4 -> {
                    promptSearchUsers();
                    pressEnterToContinue();
                }
                case 5 -> {
                    promptArchiveUser();
                    pressEnterToContinue();
                }
                case 6 -> {
                    promptRestoreUser();
                    pressEnterToContinue();
                }
                case 7 -> {
                    promptDeleteUser();
                    pressEnterToContinue();
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    public User promptLogin() {
        System.out.println("\n=== LOGIN ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = userService.loginUser(username, password);
        if (user != null) {
            System.out.println("Login successful! Welcome, " + user.getUsername() + " (" + user.getRole() + ").");
        } else {
            System.out.println("Login failed: Invalid username or password.");
        }
        return user;
    }

    public void displayAllUsers() {
        printUserTable("\n----- Active Users -----", userService.getAllActiveUsers(), "No active users found.");
    }

    public void displayArchivedUsers() {
        printUserTable("\n----- Archived Users -----", userService.getAllArchivedUsers(), "No archived users found.");
    }

    public void promptCreateUser() {
        System.out.println("\n=== CREATE / REGISTER User ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password (minimum 6 characters): ");
        String password = scanner.nextLine();

        boolean created = userService.createUser(username, password, email);
        if (created) {
            System.out.println("User '" + username.trim() + "' registered successfully!");
        } else {
            System.out.println("User was not created.");
        }
    }

    public void promptUpdateUser() {
        System.out.println("\n=== UPDATE User ===");
        displayAllUsers();
        int id = promptForInt("Enter user ID to update: ");

        User current = userService.findById(id);
        if (current == null) {
            System.out.println("User not found or invalid ID.");
            return;
        }

        String username = promptOptionalString("Username", current.getUsername());
        String email = promptOptionalString("Email", current.getEmail());
        String role = promptOptionalString("Role (ADMIN/USER)", current.getRole());

        System.out.print("New password (Enter to keep current): ");
        String passwordInput = scanner.nextLine().trim();
        String password = passwordInput.isEmpty() ? current.getPassword() : passwordInput;

        boolean updated = userService.updateUser(id, username, password, email, role);
        if (updated) {
            System.out.println("User updated successfully!");
        } else {
            System.out.println("User was not updated.");
        }
    }

    public void promptSearchUsers() {
        System.out.println("\n=== SEARCH Users ===");
        System.out.print("Enter username keyword: ");
        String keyword = scanner.nextLine();

        List<User> matches = userService.searchUsers(keyword);
        printUserTable("\n----- User Search Results ('" + keyword.trim() + "') -----",
                matches, "No matching active users found.");
    }

    public void promptArchiveUser() {
        System.out.println("\n=== ARCHIVE User ===");
        displayAllUsers();
        int id = promptForInt("Enter user ID to archive: ");

        boolean archived = userService.archiveUser(id);
        if (archived) {
            System.out.println("User ID " + id + " archived successfully!");
        } else {
            System.out.println("User was not archived.");
        }
    }

    public void promptRestoreUser() {
        System.out.println("\n=== RESTORE User ===");
        List<User> archivedUsers = userService.getAllArchivedUsers();
        printUserTable("\n----- Archived Users -----", archivedUsers, "No archived users found.");

        if (archivedUsers == null || archivedUsers.isEmpty()) {
            System.out.println("There are no archived users to restore.");
            return;
        }

        int id = promptForInt("Enter user ID to restore: ");
        boolean restored = userService.restoreUser(id);
        if (restored) {
            System.out.println("User ID " + id + " restored successfully!");
        } else {
            System.out.println("User was not restored.");
        }
    }

    public void promptDeleteUser() {
        System.out.println("\n=== DELETE User ===");
        displayAllUsers();
        int id = promptForInt("Enter user ID to permanently delete: ");

        boolean deleted = userService.deleteUser(id);
        if (deleted) {
            System.out.println("User ID " + id + " deleted successfully!");
        } else {
            System.out.println("User was not deleted.");
        }
    }

    private void printUserMenu() {
        System.out.println("\n=== USERS MANAGEMENT ===");
        System.out.println("1. View All Active Users");
        System.out.println("2. Create User");
        System.out.println("3. Update User");
        System.out.println("4. Search Users");
        System.out.println("5. Archive User");
        System.out.println("6. Restore User");
        System.out.println("7. Delete User");
        System.out.println("0. Back");
    }

    private void printUserTable(String header, List<User> users, String emptyMessage) {
        String border = "+------+--------------------+----------------------------+------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-18s | %-26s | %-10s |%n", "ID", "Username", "Email", "Role");
        System.out.println(border);

        if (users == null || users.isEmpty()) {
            String message = emptyMessage == null || emptyMessage.isEmpty() ? "No users found." : emptyMessage;
            System.out.printf("| %-66s |%n", truncate(message, 66));
            System.out.println(border);
            return;
        }

        for (User user : users) {
            String username = user.getUsername() == null ? "" : user.getUsername();
            String email = user.getEmail() == null ? "" : user.getEmail();
            String role = user.getRole() == null ? "" : user.getRole();
            System.out.printf("| %-4d | %-18s | %-26s | %-10s |%n",
                    user.getId(), truncate(username, 18), truncate(email, 26), truncate(role, 10));
        }
        System.out.println(border);
    }

    private String promptOptionalString(String label, String currentValue) {
        System.out.print(label + " [" + currentValue + "] (Enter to keep): ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? currentValue : input;
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        if (maxLength <= 3) {
            return text.substring(0, maxLength);
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private int promptForInt(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }
}
