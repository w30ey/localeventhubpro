package com.example.localeventhubpro.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.localeventhubpro.models.User;
import com.google.gson.Gson;

public class SessionManager {
    
    private static final String PREF_NAME = "LocalEventHubPref";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_DATA = "userData";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_ROLE = "userRole";
    
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;
    private static SessionManager instance;
    
    private SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }
    
    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context.getApplicationContext());
        }
        return instance;
    }
    
    public void saveUser(User user) {
        Gson gson = new Gson();
        String userJson = gson.toJson(user);
        
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_DATA, userJson);
        editor.putString(KEY_USER_ID, user.getId());
        editor.putString(KEY_USER_ROLE, user.getRole());
        editor.apply();
    }
    
    public User getUser() {
        String userJson = pref.getString(KEY_USER_DATA, null);
        if (userJson != null) {
            Gson gson = new Gson();
            return gson.fromJson(userJson, User.class);
        }
        return null;
    }
    
    public String getUserId() {
        return pref.getString(KEY_USER_ID, null);
    }
    
    public String getUserRole() {
        return pref.getString(KEY_USER_ROLE, null);
    }
    
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGged_IN, false);
    }
    
    public boolean isAdmin() {
        return "admin".equals(getUserRole());
    }
    
    public boolean isOrganizer() {
        return "organizer".equals(getUserRole());
    }
    
    public boolean isUser() {
        return "user".equals(getUserRole());
    }
    
    public void clearSession() {
        editor.clear();
        editor.apply();
    }
    
    public void saveFavorite(String eventId, boolean isFavorite) {
        editor.putBoolean("fav_" + eventId, isFavorite);
        editor.apply();
    }
    
    public boolean isFavorite(String eventId) {
        return pref.getBoolean("fav_" + eventId, false);
    }
}