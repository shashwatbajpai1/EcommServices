package com.ecommerce.api.service;

import com.ecommerce.api.dto.auth.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service for authentication operations
 * Now with JSON file persistence
 */
@Service
public class AuthService {

    private final Map<Long, UserData> users = new ConcurrentHashMap<>();
    private final Map<String, Long> emailToUserId = new ConcurrentHashMap<>();
    private final AtomicLong userIdCounter = new AtomicLong(1);
    private final ObjectMapper objectMapper;
    private final File usersFile;

    public AuthService() {
        // Initialize Jackson ObjectMapper
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        
        // Define the JSON file location in the workspace
        this.usersFile = new File("users-data.json");
        
        // Load existing users from file on startup
        loadUsersFromFile();
    }

    public AuthResponse register(RegisterRequest request) {
        // Check if email already exists
        if (emailToUserId.containsKey(request.email())) {
            throw new IllegalArgumentException("Email already registered");
        }

        // Create new user
        Long userId = userIdCounter.getAndIncrement();
        UserData userData = new UserData(
            userId,
            request.username(),
            request.email(),
            request.password(), // In production, hash this!
            request.firstName(),
            request.lastName(),
            request.phone()
        );

        users.put(userId, userData);
        emailToUserId.put(request.email(), userId);

        // Persist to file
        saveUsersToFile();

        // Generate tokens (simplified - in production use JWT library)
        String accessToken = "access_token_" + userId + "_" + System.currentTimeMillis();
        String refreshToken = "refresh_token_" + userId + "_" + System.currentTimeMillis();

        return new AuthResponse(
            userId,
            userData.username(),
            userData.email(),
            userData.firstName(),
            userData.lastName(),
            accessToken,
            refreshToken,
            "Bearer",
            3600,
            List.of("ROLE_USER")
        );
    }

    public LoginResponse login(LoginRequest request) {
        // Find user by email
        Long userId = emailToUserId.get(request.email());
        if (userId == null) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        UserData userData = users.get(userId);
        if (!userData.password().equals(request.password())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        // Generate tokens
        String accessToken = "access_token_" + userId + "_" + System.currentTimeMillis();
        String refreshToken = "refresh_token_" + userId + "_" + System.currentTimeMillis();

        return new LoginResponse(
            userData.email(),
            accessToken,
            refreshToken,
            3600,
            List.of("ROLE_USER")
        );
    }

    public TokenResponse refreshToken(RefreshTokenRequest request) {
        // Simplified token refresh - in production validate the refresh token
        String newAccessToken = "access_token_refreshed_" + System.currentTimeMillis();
        return new TokenResponse(newAccessToken, "Bearer", 3600);
    }

    /**
     * Load users from JSON file on startup
     */
    private void loadUsersFromFile() {
        if (!usersFile.exists()) {
            System.out.println("No existing users file found. Starting with empty users.");
            return;
        }

        try {
            List<UserData> userList = objectMapper.readValue(
                usersFile, 
                new TypeReference<List<UserData>>() {}
            );

            // Restore users to the maps
            for (UserData userData : userList) {
                users.put(userData.id(), userData);
                emailToUserId.put(userData.email(), userData.id());
                
                // Update counter to be higher than the highest existing ID
                if (userData.id() >= userIdCounter.get()) {
                    userIdCounter.set(userData.id() + 1);
                }
            }

            System.out.println("Loaded " + userList.size() + " users from file.");
        } catch (IOException e) {
            System.err.println("Error loading users from file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Save all users to JSON file
     */
    private void saveUsersToFile() {
        try {
            List<UserData> userList = new ArrayList<>(users.values());
            objectMapper.writeValue(usersFile, userList);
            System.out.println("Saved " + userList.size() + " users to file: " + usersFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Error saving users to file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Internal user data class
    private record UserData(
        Long id,
        String username,
        String email,
        String password,
        String firstName,
        String lastName,
        String phone
    ) {}
}
