package com.example.localeventhubpro.utils;

import android.content.Context;
import android.net.Uri;

import com.example.localeventhubpro.Event;
import com.example.localeventhubpro.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class FirebaseHelper {

    private static FirebaseHelper instance;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private FirebaseStorage storage;
    private Context context;

    // Collection names
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_EVENTS = "events";
    public static final String COLLECTION_FAVORITES = "favorites";

    private FirebaseHelper(Context context) {
        this.context = context;
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        storage = FirebaseStorage.getInstance();
    }

    public static synchronized FirebaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new FirebaseHelper(context);
        }
        return instance;
    }

    // ==================== AUTHENTICATION ====================

    public void loginUser(String email, String password, OnAuthCompleteListener listener) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        if (user != null) {
                            getUserData(user.getUid(), new OnUserDataListener() {
                                @Override
                                public void onSuccess(User userData) {
                                    listener.onSuccess(userData);
                                }

                                @Override
                                public void onError(String error) {
                                    listener.onError(error);
                                }
                            });
                        }
                    } else {
                        listener.onError("Login failed: " + task.getException().getMessage());
                    }
                });
    }

    public void registerUser(String email, String password, String username,
                           String role, String district, OnAuthCompleteListener listener) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        if (firebaseUser != null) {
                            User user = new User(
                                    firebaseUser.getUid(),
                                    username,
                                    email,
                                    role,
                                    district,
                                    new Date()
                            );

                            // Save user to Firestore
                            db.collection(COLLECTION_USERS)
                                    .document(firebaseUser.getUid())
                                    .set(user)
                                    .addOnCompleteListener(saveTask -> {
                                        if (saveTask.isSuccessful()) {
                                            listener.onSuccess(user);
                                        } else {
                                            listener.onError("Failed to save user data");
                                        }
                                    });
                        }
                    } else {
                        listener.onError("Registration failed: " + task.getException().getMessage());
                    }
                });
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public void logout() {
        auth.signOut();
    }

    // ==================== EVENTS ====================

    public void createEvent(Event event, OnEventCompleteListener listener) {
        String eventId = db.collection(COLLECTION_EVENTS).document().getId();
        event.setId(eventId);
        event.setCreatedAt(new Date());

        db.collection(COLLECTION_EVENTS)
                .document(eventId)
                .set(event)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        listener.onSuccess(event);
                    } else {
                        listener.onError("Failed to create event");
                    }
                });
    }

    public void updateEvent(Event event, OnEventCompleteListener listener) {
        db.collection(COLLECTION_EVENTS)
                .document(event.getId())
                .set(event)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        listener.onSuccess(event);
                    } else {
                        listener.onError("Failed to update event");
                    }
                });
    }

    public void deleteEvent(String eventId, OnEventCompleteListener listener) {
        db.collection(COLLECTION_EVENTS)
                .document(eventId)
                .delete()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        listener.onSuccess(null);
                    } else {
                        listener.onError("Failed to delete event");
                    }
                });
    }

    public void approveEvent(String eventId, OnEventCompleteListener listener) {
        db.collection(COLLECTION_EVENTS)
                .document(eventId)
                .update("approved", true, "approvedAt", new Date())
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        listener.onSuccess(null);
                    } else {
                        listener.onError("Failed to approve event");
                    }
                });
    }

    public void rejectEvent(String eventId, OnEventCompleteListener listener) {
        db.collection(COLLECTION_EVENTS)
                .document(eventId)
                .update("approved", false, "rejectedAt", new Date())
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        listener.onSuccess(null);
                    } else {
                        listener.onError("Failed to reject event");
                    }
                });
    }

    // ==================== QUERIES ====================

    public CollectionReference getEventsCollection() {
        return db.collection(COLLECTION_EVENTS);
    }

    public Query getApprovedEvents() {
        return db.collection(COLLECTION_EVENTS)
                .whereEqualTo("approved", true)
                .orderBy("date", Query.Direction.ASCENDING);
    }

    public Query getPendingEvents() {
        return db.collection(COLLECTION_EVENTS)
                .whereEqualTo("approved", false)
                .orderBy("createdAt", Query.Direction.DESCENDING);
    }

    public Query getEventsByDistrict(String district) {
        return db.collection(COLLECTION_EVENTS)
                .whereEqualTo("approved", true)
                .whereEqualTo("district", district)
                .orderBy("date", Query.Direction.ASCENDING);
    }

    public Query getEventsByOrganizer(String organizerId) {
        return db.collection(COLLECTION_EVENTS)
                .whereEqualTo("organizerId", organizerId)
                .orderBy("createdAt", Query.Direction.DESCENDING);
    }

    // ==================== FAVORITES ====================

    public void toggleFavorite(String userId, String eventId, OnFavoriteCompleteListener listener) {
        DocumentReference favoriteRef = db.collection(COLLECTION_FAVORITES)
                .document(userId + "_" + eventId);

        favoriteRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document.exists()) {
                    // Remove from favorites
                    favoriteRef.delete().addOnCompleteListener(deleteTask -> {
                        if (deleteTask.isSuccessful()) {
                            listener.onSuccess(false); // removed
                        } else {
                            listener.onError("Failed to remove favorite");
                        }
                    });
                } else {
                    // Add to favorites
                    Map<String, Object> favorite = new HashMap<>();
                    favorite.put("userId", userId);
                    favorite.put("eventId", eventId);
                    favorite.put("createdAt", new Date());

                    favoriteRef.set(favorite).addOnCompleteListener(addTask -> {
                        if (addTask.isSuccessful()) {
                            listener.onSuccess(true); // added
                        } else {
                            listener.onError("Failed to add favorite");
                        }
                    });
                }
            }
        });
    }

    public Query getUserFavorites(String userId) {
        return db.collection(COLLECTION_FAVORITES)
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING);
    }

    public void checkIfFavorite(String userId, String eventId, OnFavoriteCheckListener listener) {
        db.collection(COLLECTION_FAVORITES)
                .document(userId + "_" + eventId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        listener.onResult(task.getResult().exists());
                    } else {
                        listener.onResult(false);
                    }
                });
    }

    // ==================== STORAGE ====================

    public StorageReference getStorageReference() {
        return storage.getReference();
    }

    public void uploadEventImage(Uri imageUri, String eventId, OnImageUploadListener listener) {
        StorageReference imageRef = storage.getReference()
                .child("event_images")
                .child(eventId + ".jpg");

        imageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        listener.onSuccess(uri.toString());
                    });
                })
                .addOnFailureListener(e -> {
                    listener.onError("Failed to upload image");
                });
    }

    // ==================== LISTENERS ====================

    public interface OnAuthCompleteListener {
        void onSuccess(User user);
        void onError(String error);
    }

    public interface OnEventCompleteListener {
        void onSuccess(Event event);
        void onError(String error);
    }

    public interface OnUserDataListener {
        void onSuccess(User user);
        void onError(String error);
    }

    public interface OnFavoriteCompleteListener {
        void onSuccess(boolean isAdded);
        void onError(String error);
    }

    public interface OnFavoriteCheckListener {
        void onResult(boolean isFavorite);
    }

    public interface OnImageUploadListener {
        void onSuccess(String imageUrl);
        void onError(String error);
    }

    private void getUserData(String userId, OnUserDataListener listener) {
        db.collection(COLLECTION_USERS)
                .document(userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            User user = document.toObject(User.class);
                            listener.onSuccess(user);
                        } else {
                            listener.onError("User data not found");
                        }
                    } else {
                        listener.onError("Failed to get user data");
                    }
                });
    }
}
