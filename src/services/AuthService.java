package services;

import models.*;

import java.util.ArrayList;
import java.util.List;

public class AuthService {
    private List<User> users;
    private User currentUser;

    public AuthService() {
        users = new ArrayList<>();
        // Pre-populate some users for testing
        users.add(new Admin("1", "Admin User", "admin@uni.edu", "admin123"));
        users.add(new HOD("2", "HOD Dr. Smith", "hod@uni.edu", "hod123"));
        users.add(new Teacher("3", "John Teacher", "teacher@uni.edu", "pass123"));
        users.add(new Student("4", "Alice Student", "student@uni.edu", "pass123"));
        users.add(new Driver("5", "Bob Driver", "driver@uni.edu", "driver123"));
        users.add(new FinanceStaff("6", "Finance Dept", "finance@uni.edu", "finance123"));
    }

    public boolean login(String email, String password) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getPassword().equals(password)) {
                currentUser = u;
                return true;
            }
        }
        return false;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public List<User> getAllUsers() {
        return users;
    }

    public boolean register(String name, String email, String password, Role role) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return false; // Email already exists
            }
        }
        String id = String.valueOf(users.size() + 1);
        User newUser = switch (role) {
            case STUDENT -> new Student(id, name, email, password);
            case TEACHER -> new Teacher(id, name, email, password);
            case HOD -> new HOD(id, name, email, password);
            case ADMIN -> new Admin(id, name, email, password);
            case DRIVER -> new Driver(id, name, email, password);
            case FINANCE -> new FinanceStaff(id, name, email, password);
        };
        users.add(newUser);
        return true;
    }
}
