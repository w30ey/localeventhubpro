package com.example.localeventhubpro.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.localeventhubpro.models.Event;
import com.example.localeventhubpro.utils.FirebaseHelper;
import com.google.firebase.firestore.*;
import java.util.*;

public class EventViewModel extends ViewModel {
    
    private MutableLiveData<List<Event>> events = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<List<Event>> pendingEvents = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<List<Event>> favoriteEvents = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    
    private FirebaseHelper firebaseHelper;
    private ListenerRegistration eventsListener;
    private ListenerRegistration pendingListener;
    private ListenerRegistration favoritesListener;
    
    public void init(FirebaseHelper helper) {
        this.firebaseHelper = helper;
        loadApprovedEvents();
    }
    
    public void loadApprovedEvents() {
        isLoading.setValue(true);
        
        if (eventsListener != null) {
            eventsListener.remove();
        }
        
        eventsListener = firebaseHelper.getApprovedEvents()
            .addSnapshotListener((querySnapshot, error) -> {
                isLoading.setValue(false);
                
                if (error != null) {
                    errorMessage.setValue("Error loading events: " + error.getMessage());
                    return;
                }
                
                if (querySnapshot != null) {
                    List<Event> eventList = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Event event = doc.toObject(Event.class);
                        if (event != null) {
                            event.setId(doc.getId());
                            eventList.add(event);
                        }
                    }
                    events.setValue(eventList);
                }
            });
    }
    
    public void loadPendingEvents() {
        if (pendingListener != null) {
            pendingListener.remove();
        }
        
        pendingListener = firebaseHelper.getPendingEvents()
            .addSnapshotListener((querySnapshot, error) -> {
                if (error != null) {
                    errorMessage.setValue("Error loading pending events: " + error.getMessage());
                    return;
                }
                
                if (querySnapshot != null) {
                    List<Event> pendingList = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Event event = doc.toObject(Event.class);
                        if (event != null) {
                            event.setId(doc.getId());
                            pendingList.add(event);
                        }
                    }
                    pendingEvents.setValue(pendingList);
                }
            });
    }
    
    public void loadEventsByDistrict(String district) {
        isLoading.setValue(true);
        
        if (eventsListener != null) {
            eventsListener.remove();
        }
        
        eventsListener = firebaseHelper.getEventsByDistrict(district)
            .addSnapshotListener((querySnapshot, error) -> {
                isLoading.setValue(false);
                
                if (error != null) {
                    errorMessage.setValue("Error filtering events: " + error.getMessage());
                    return;
                }
                
                if (querySnapshot != null) {
                    List<Event> eventList = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Event event = doc.toObject(Event.class);
                        if (event != null) {
                            event.setId(doc.getId());
                            eventList.add(event);
                        }
                    }
                    events.setValue(eventList);
                }
            });
    }
    
    public void loadUserFavorites(String userId) {
        if (favoritesListener != null) {
            favoritesListener.remove();
        }
        
        favoritesListener = firebaseHelper.getUserFavorites(userId)
            .addSnapshotListener((querySnapshot, error) -> {
                if (error != null) {
                    errorMessage.setValue("Error loading favorites: " + error.getMessage());
                    return;
                }
                
                if (querySnapshot != null) {
                    List<String> favoriteIds = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        String eventId = doc.getString("eventId");
                        if (eventId != null) {
                            favoriteIds.add(eventId);
                        }
                    }
                    
                    // Now fetch the actual event details
                    loadFavoriteEventsDetails(favoriteIds);
                }
            });
    }
    
    private void loadFavoriteEventsDetails(List<String> eventIds) {
        if (eventIds.isEmpty()) {
            favoriteEvents.setValue(new ArrayList<>());
            return;
        }
        
        firebaseHelper.getEventsCollection()
            .whereIn(FieldPath.documentId(), eventIds)
            .whereEqualTo("approved", true)
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    List<Event> favList = new ArrayList<>();
                    for (DocumentSnapshot doc : task.getResult()) {
                        Event event = doc.toObject(Event.class);
                        if (event != null) {
                            event.setId(doc.getId());
                            favList.add(event);
                        }
                    }
                    favoriteEvents.setValue(favList);
                }
            });
    }
    
    public void createEvent(Event event, FirebaseHelper.OnEventCompleteListener listener) {
        firebaseHelper.createEvent(event, listener);
    }
    
    public void updateEvent(Event event, FirebaseHelper.OnEventCompleteListener listener) {
        firebaseHelper.updateEvent(event, listener);
    }
    
    public void deleteEvent(String eventId, FirebaseHelper.OnEventCompleteListener listener) {
        firebaseHelper.deleteEvent(eventId, listener);
    }
    
    public void approveEvent(String eventId, FirebaseHelper.OnEventCompleteListener listener) {
        firebaseHelper.approveEvent(eventId, listener);
    }
    
    public void rejectEvent(String eventId, FirebaseHelper.OnEventCompleteListener listener) {
        firebaseHelper.rejectEvent(eventId, listener);
    }
    
    public void toggleFavorite(String userId, String eventId, FirebaseHelper.OnFavoriteCompleteListener listener) {
        firebaseHelper.toggleFavorite(userId, eventId, listener);
    }
    
    public void checkFavorite(String userId, String eventId, FirebaseHelper.OnFavoriteCheckListener listener) {
        firebaseHelper.checkIfFavorite(userId, eventId, listener);
    }
    
    public LiveData<List<Event>> getEvents() {
        return events;
    }
    
    public LiveData<List<Event>> getPendingEventsLiveData() {
        return pendingEvents;
    }
    
    public LiveData<List<Event>> getFavoriteEvents() {
        return favoriteEvents;
    }
    
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
    
    @Override
    protected void onCleared() {
        super.onCleared();
        if (eventsListener != null) eventsListener.remove();
        if (pendingListener != null) pendingListener.remove();
        if (favoritesListener != null) favoritesListener.remove();
    }
}