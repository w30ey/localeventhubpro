package com.example.localeventhubpro.viewmodels;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.localeventhubpro.models.User;
import com.example.localeventhubpro.utils.FirebaseHelper;

public class AuthViewModel extends ViewModel {
    
    private MutableLiveData<User> currentUser = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    
    private FirebaseHelper firebaseHelper;
    
    public void init(Context context) {
        firebaseHelper = FirebaseHelper.getInstance(context.getApplicationContext());
    }
    
    public void login(String email, String password) {
        isLoading.setValue(true);
        firebaseHelper.loginUser(email, password, new FirebaseHelper.OnAuthCompleteListener() {
            @Override
            public void onSuccess(User user) {
                currentUser.setValue(user);
                isLoading.setValue(false);
            }

            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
                isLoading.setValue(false);
            }
        });
    }
    
    public void register(String email, String password, String username, 
                        String role, String district) {
        isLoading.setValue(true);
        firebaseHelper.registerUser(email, password, username, role, district, new FirebaseHelper.OnAuthCompleteListener() {
            @Override
            public void onSuccess(User user) {
                currentUser.setValue(user);
                isLoading.setValue(false);
            }

            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
                isLoading.setValue(false);
            }
        });
    }
    
    public void logout() {
        firebaseHelper.logout();
        currentUser.setValue(null);
    }
    
    public LiveData<User> getCurrentUser() {
        return currentUser;
    }
    
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
    
    public boolean isLoggedIn() {
        return firebaseHelper.isLoggedIn();
    }
}