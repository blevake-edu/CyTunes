package com.example.cytunes;

public class User {

    private static String currentUserId = null;
    private static String currentUserName = null;

    // Save user ID
    public static void login(String userId, String username) {
        currentUserId = userId;
        currentUserName = username;
    }

    // Get user ID
    public static String getUserId() {
        return currentUserId;
    }

    public static String getCurrentUserName() {
        return currentUserName;
    }

    // Clear session (logout)
    public static void logout() {
        currentUserId = null;
        currentUserName = null;
    }

    // Check if user is logged in
    public static boolean isLoggedIn() {
        return currentUserId != null;
    }
}

