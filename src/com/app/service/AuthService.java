package com.app.service;

import com.app.model.Role;
import com.app.model.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class AuthService {
    private final UserService userService;
    private User currentUser;

    public AuthService(UserService userService) {
        this.userService = userService;
    }

    public enum AuthResult {
        SUCCESS("Login successful!"),
        INVALID_CREDENTIALS("Invalid username/email or password."),
        ACCOUNT_DISABLED("Your account is currently disabled. Contact an administrator."),
        USER_NOT_FOUND("User account not found.");

        private final String message;

        AuthResult(String message) {
            this.message = message;
        }

        public String getMessage() { return message; }
    }

    public AuthResult login(String usernameOrEmail, String password) {
        if (usernameOrEmail == null || password == null || usernameOrEmail.trim().isEmpty() || password.trim().isEmpty()) {
            return AuthResult.INVALID_CREDENTIALS;
        }

        Optional<User> userOpt = userService.findByUsername(usernameOrEmail);
        if (!userOpt.isPresent()) {
            userOpt = userService.findByEmail(usernameOrEmail);
        }

        if (!userOpt.isPresent()) {
            return AuthResult.USER_NOT_FOUND;
        }

        User user = userOpt.get();
        if (!user.isActive()) {
            return AuthResult.ACCOUNT_DISABLED;
        }

        boolean valid = PasswordHasher.verifyPassword(password, user.getSalt(), user.getPasswordHash());
        if (valid) {
            user.setLastLogin(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            userService.updateUser(user);
            this.currentUser = user;
            return AuthResult.SUCCESS;
        } else {
            return AuthResult.INVALID_CREDENTIALS;
        }
    }

    public void logout() {
        this.currentUser = null;
    }

    public boolean register(String username, String fullName, String email, String password, Role role, String phone, String securityQuestion, String securityAnswer) {
        return userService.createUser(username, fullName, email, password, role, phone, securityQuestion, securityAnswer);
    }

    public boolean resetPasswordWithSecurityAnswer(String username, String answer, String newPassword) {
        Optional<User> userOpt = userService.findByUsername(username);
        if (!userOpt.isPresent()) return false;

        User user = userOpt.get();
        if (user.getSecurityAnswerHash() == null || user.getSecurityAnswerHash().isEmpty()) return false;

        boolean matches = PasswordHasher.verifyPassword(answer.toLowerCase().trim(), user.getSalt(), user.getSecurityAnswerHash());
        if (matches) {
            String newSalt = PasswordHasher.generateSalt();
            String newHash = PasswordHasher.hashPassword(newPassword, newSalt);
            user.setSalt(newSalt);
            user.setPasswordHash(newHash);
            return userService.updateUser(user);
        }
        return false;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == Role.ADMIN;
    }
}
