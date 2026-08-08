package com.app.service;

import com.app.dao.DataStorage;
import com.app.model.Role;
import com.app.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class UserService {
    private final List<User> userList;

    public UserService() {
        this.userList = DataStorage.loadUsers();
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(userList);
    }

    public Optional<User> findById(String id) {
        return userList.stream().filter(u -> u.getId().equals(id)).findFirst();
    }

    public Optional<User> findByUsername(String username) {
        return userList.stream().filter(u -> u.getUsername().equalsIgnoreCase(username.trim())).findFirst();
    }

    public Optional<User> findByEmail(String email) {
        return userList.stream().filter(u -> u.getEmail().equalsIgnoreCase(email.trim())).findFirst();
    }

    public boolean isUsernameTaken(String username) {
        return findByUsername(username).isPresent();
    }

    public boolean isEmailTaken(String email) {
        return findByEmail(email).isPresent();
    }

    public List<User> searchUsers(String query, Role roleFilter) {
        String lowerQuery = query.toLowerCase().trim();
        return userList.stream().filter(u -> {
            boolean matchesQuery = lowerQuery.isEmpty() ||
                    u.getUsername().toLowerCase().contains(lowerQuery) ||
                    u.getFullName().toLowerCase().contains(lowerQuery) ||
                    u.getEmail().toLowerCase().contains(lowerQuery);
            boolean matchesRole = roleFilter == null || u.getRole() == roleFilter;
            return matchesQuery && matchesRole;
        }).collect(Collectors.toList());
    }

    public boolean createUser(String username, String fullName, String email, String password, Role role, String phone, String securityQuestion, String securityAnswer) {
        if (isUsernameTaken(username) || isEmailTaken(email)) {
            return false;
        }
        String salt = PasswordHasher.generateSalt();
        String passwordHash = PasswordHasher.hashPassword(password, salt);

        String ansHash = securityAnswer != null && !securityAnswer.trim().isEmpty() ?
                PasswordHasher.hashPassword(securityAnswer.toLowerCase().trim(), salt) : "";

        User newUser = new User(
                UUID.randomUUID().toString(),
                username.trim(),
                fullName.trim(),
                email.trim(),
                passwordHash,
                salt,
                role != null ? role : Role.USER,
                phone != null ? phone.trim() : "",
                securityQuestion,
                ansHash
        );
        userList.add(newUser);
        return DataStorage.saveUsers(userList);
    }

    public boolean updateUser(User updatedUser) {
        for (int i = 0; i < userList.size(); i++) {
            if (userList.get(i).getId().equals(updatedUser.getId())) {
                userList.set(i, updatedUser);
                return DataStorage.saveUsers(userList);
            }
        }
        return false;
    }

    public boolean toggleUserStatus(String userId) {
        Optional<User> userOpt = findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setActive(!user.isActive());
            return DataStorage.saveUsers(userList);
        }
        return false;
    }

    public boolean updateUserRole(String userId, Role newRole) {
        Optional<User> userOpt = findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setRole(newRole);
            return DataStorage.saveUsers(userList);
        }
        return false;
    }

    public boolean deleteUser(String userId) {
        boolean removed = userList.removeIf(u -> u.getId().equals(userId));
        if (removed) {
            DataStorage.saveUsers(userList);
        }
        return removed;
    }

    public boolean changePassword(String userId, String oldPassword, String newPassword) {
        Optional<User> userOpt = findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (PasswordHasher.verifyPassword(oldPassword, user.getSalt(), user.getPasswordHash())) {
                String newSalt = PasswordHasher.generateSalt();
                String newHash = PasswordHasher.hashPassword(newPassword, newSalt);
                user.setSalt(newSalt);
                user.setPasswordHash(newHash);
                return DataStorage.saveUsers(userList);
            }
        }
        return false;
    }

    public int getTotalCount() { return userList.size(); }
    public long getActiveCount() { return userList.stream().filter(User::isActive).count(); }
    public long getAdminCount() { return userList.stream().filter(u -> u.getRole() == Role.ADMIN).count(); }
}
