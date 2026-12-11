package com.example.dinepick;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    // Name of the SharedPreferences file used to store session data
    private static final String PREF_NAME = "DinePickSession";

    // Keys used to store the username and account role
    private static final String KEY_USERNAME = "username";
    private static final String KEY_ROLE = "role";

    // Account roles
    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";

    // SharedPreferences object for saving and retrieving session data
    private final SharedPreferences preferences;

    public SessionManager(Context context) {

        // Open or create the session preferences file
        preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    // Save the session of a regular user
    public void saveUserSession(String username) {

        preferences.edit()
                .clear()
                .putString(KEY_USERNAME, username)
                .putString(KEY_ROLE, ROLE_USER)
                .apply();
    }

    // Save the session of an admin
    public void saveAdminSession(String username) {

        preferences.edit()
                .clear()
                .putString(KEY_USERNAME, username)
                .putString(KEY_ROLE, ROLE_ADMIN)
                .apply();
    }

    // Get the username of the currently logged-in account
    public String getUsername() {
        return preferences.getString(KEY_USERNAME, null);
    }

    // Get the role of the currently logged-in account
    public String getRole() {
        return preferences.getString(KEY_ROLE, null);
    }

    // Check whether a valid session exists
    public boolean isLoggedIn() {

        String username = getUsername();
        String role = getRole();

        return username != null
                && !username.trim().isEmpty()
                && (ROLE_USER.equals(role) || ROLE_ADMIN.equals(role));
    }

    // Remove all saved session data when the user logs out
    public void logout() {
        preferences.edit().clear().apply();
    }
}