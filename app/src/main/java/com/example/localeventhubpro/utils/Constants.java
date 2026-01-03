package com.example.localeventhubpro.utils;

public class Constants {
    
    // Collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_EVENTS = "events";
    public static final String COLLECTION_FAVORITES = "favorites";
    
    // Event categories
    public static final String[] CATEGORIES = {
        "Music", "Art", "Food", "Sports", 
        "Business", "Education", "Technology", "Culture"
    };
    
    // Districts
    public static final String[] DISTRICTS = {
        "Bole", "Arada", "Yeka", "Nifas Silk"
    };
    
    // Shared Preferences keys
    public static final String PREF_FIRST_LAUNCH = "first_launch";
    public static final String PREF_DARK_MODE = "dark_mode";
    
    // Request codes
    public static final int RC_SIGN_IN = 123;
    public static final int RC_IMAGE_PICK = 456;
    public static final int RC_CAMERA = 789;
    
    // Extras
    public static final String EXTRA_EVENT_ID = "event_id";
    public static final String EXTRA_EVENT = "event";
    public static final String EXTRA_USER = "user";
    public static final String EXTRA_ROLE = "role";
}