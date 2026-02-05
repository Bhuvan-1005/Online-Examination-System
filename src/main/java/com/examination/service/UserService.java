package com.examination.service;

import com.examination.dao.UserDAO;
import com.examination.model.User;
import com.examination.model.User.UserRole;

import java.util.List;

/**
 * Service class for User-related operations
 */
public class UserService {
    private UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Register a new user
     */
    public boolean registerUser(String username, String password, String email, 
                                 String fullName, String phone, UserRole role) {
        // Check if username already exists
        if (userDAO.findByUsername(username) != null) {
            System.out.println("Username already exists!");
            return false;
        }

        User user = new User(username, password, email, fullName, phone, role);
        return userDAO.createUser(user);
    }

    /**
     * Login user
     */
    public User login(String username, String password) {
        User user = userDAO.validateLogin(username, password);
        if (user != null) {
            System.out.println("Login successful! Welcome " + user.getFullName());
            return user;
        } else {
            System.out.println("Invalid credentials!");
            return null;
        }
    }

    /**
     * Get user by ID
     */
    public User getUserById(int userId) {
        return userDAO.findById(userId);
    }

    /**
     * Get all students
     */
    public List<User> getAllStudents() {
        return userDAO.findByRole(UserRole.STUDENT);
    }

    /**
     * Get all instructors
     */
    public List<User> getAllInstructors() {
        return userDAO.findByRole(UserRole.INSTRUCTOR);
    }

    /**
     * Update user profile
     */
    public boolean updateUserProfile(User user) {
        return userDAO.updateUser(user);
    }

    /**
     * Display all users (for admin)
     */
    public void displayAllUsers() {
        List<User> users = userDAO.getAllUsers();
        System.out.println("\n=== All Users ===");
        System.out.printf("%-5s %-15s %-25s %-30s %-12s %-10s%n", 
                          "ID", "Username", "Full Name", "Email", "Phone", "Role");
        System.out.println("=".repeat(100));
        
        for (User user : users) {
            System.out.printf("%-5d %-15s %-25s %-30s %-12s %-10s%n",
                            user.getUserId(), user.getUsername(), user.getFullName(),
                            user.getEmail(), user.getPhone(), user.getRole());
        }
    }
}
