package com.daily_diary.service;

import com.daily_diary.dao.UserDAO;
import com.daily_diary.entity.User;
import org.mindrot.jbcrypt.BCrypt;

import java.util.regex.Pattern;

public class UserService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User registerUser(String name, String email, String rawPassword) {
        String cleanName = validateName(name);
        String cleanEmail = validateEmail(email);
        String passwordHash = hashPassword(validatePassword(rawPassword));

        User existing = userDAO.findByEmail(cleanEmail);
        if (existing != null) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        User user = new User(cleanName, cleanEmail, passwordHash);
        return userDAO.save(user);
    }

    public User authenticate(String email, String rawPassword) {
        if (email == null || rawPassword == null) {
            return null;
        }
        User user = userDAO.findByEmail(email.trim());
        if (user == null) {
            return null;
        }
        if (BCrypt.checkpw(rawPassword, user.getPasswordHash())) {
            return user;
        }
        return null;
    }

    public String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    private String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required.");
        }
        String cleaned = name.trim();
        if (cleaned.length() < 2 || cleaned.length() > 100) {
            throw new IllegalArgumentException("Name must be between 2 and 100 characters.");
        }
        return cleaned;
    }

    private String validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }
        String cleaned = email.trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(cleaned).matches()) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        return cleaned;
    }

    private String validatePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }
        if (rawPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        return rawPassword;
    }
}
