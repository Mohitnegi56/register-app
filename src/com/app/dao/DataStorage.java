package com.app.dao;

import com.app.model.Role;
import com.app.model.User;
import com.app.service.PasswordHasher;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class DataStorage {
    private static final String DATA_DIR = "data";
    private static final String FILE_PATH = DATA_DIR + File.separator + "users.dat";
    private static final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public static List<User> loadUsers() {
        lock.readLock().lock();
        try {
            ensureDirectoryExists();
            File file = new File(FILE_PATH);
            if (!file.exists()) {
                List<User> initialList = new ArrayList<>();
                initialList.add(createDefaultAdmin());
                initialList.add(createDefaultDemoUser());
                saveUsersInternal(initialList);
                return initialList;
            }

            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                @SuppressWarnings("unchecked")
                List<User> users = (List<User>) ois.readObject();
                return users != null ? users : new ArrayList<>();
            } catch (Exception e) {
                System.err.println("Warning: Could not read user database file, recreating default accounts. Error: " + e.getMessage());
                List<User> initialList = new ArrayList<>();
                initialList.add(createDefaultAdmin());
                saveUsersInternal(initialList);
                return initialList;
            }
        } finally {
            lock.readLock().unlock();
        }
    }

    public static boolean saveUsers(List<User> users) {
        lock.writeLock().lock();
        try {
            return saveUsersInternal(users);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private static boolean saveUsersInternal(List<User> users) {
        ensureDirectoryExists();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            oos.writeObject(users);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static void ensureDirectoryExists() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Failed to create data directory: " + e.getMessage());
        }
    }

    private static User createDefaultAdmin() {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword("Admin@123", salt);
        String ansSalt = PasswordHasher.generateSalt();
        String ansHash = PasswordHasher.hashPassword("java", ansSalt);

        User admin = new User(
            UUID.randomUUID().toString(),
            "admin",
            "System Administrator",
            "admin@registerapp.com",
            hash,
            salt,
            Role.ADMIN,
            "+1-800-555-0199",
            "What is your primary programming language?",
            ansHash
        );
        return admin;
    }

    private static User createDefaultDemoUser() {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword("User@123", salt);
        String ansSalt = PasswordHasher.generateSalt();
        String ansHash = PasswordHasher.hashPassword("blue", ansSalt);

        User user = new User(
            UUID.randomUUID().toString(),
            "johndoe",
            "John Doe",
            "john.doe@example.com",
            hash,
            salt,
            Role.USER,
            "+1-555-0142",
            "What is your favorite color?",
            ansHash
        );
        return user;
    }
}
