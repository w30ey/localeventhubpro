package com.example.localeventhubpro.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.localeventhubpro.LoginActivity;
import com.example.localeventhubpro.R;
import com.example.localeventhubpro.databinding.ActivityProfileBinding;
import com.example.localeventhubpro.models.User;
import com.example.localeventhubpro.utils.FirebaseHelper;
import com.example.localeventhubpro.utils.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ProfileActivity extends AppCompatActivity {
    
    private ActivityProfileBinding binding;
    private SessionManager sessionManager;
    private FirebaseHelper firebaseHelper;
    private User currentUser;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        sessionManager = SessionManager.getInstance(this);
        firebaseHelper = FirebaseHelper.getInstance(this);
        currentUser = sessionManager.getUser();
        
        setupUI();
        loadUserData();
        setupListeners();
    }
    
    private void setupUI() {
        // Setup toolbar
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        // Setup role badge
        setupRoleBadge();
    }
    
    private void setupRoleBadge() {
        if (currentUser != null) {
            String role = currentUser.getRole();
            int bgColor = R.color.primary;
            String roleText = "User";
            
            switch (role) {
                case "admin":
                    bgColor = R.color.error_red;
                    roleText = "Admin";
                    break;
                case "organizer":
                    bgColor = R.color.success_green;
                    roleText = "Organizer";
                    break;
            }
            
            binding.textRole.setBackgroundResource(bgColor);
            binding.textRole.setText(roleText);
        }
    }
    
    private void loadUserData() {
        if (currentUser != null) {
            binding.textUsername.setText(currentUser.getUsername());
            binding.textEmail.setText(currentUser.getEmail());
            binding.textDistrict.setText(currentUser.getDistrict());
            
            // Load user stats
            loadUserStats();
        }
    }
    
    private void loadUserStats() {
        String userId = currentUser.getId();
        
        // Get events created by user (if organizer)
        if (currentUser.isOrganizer()) {
            firebaseHelper.getEventsByOrganizer(userId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    int eventCount = querySnapshot.size();
                    binding.textEventsCreated.setText(String.valueOf(eventCount));
                });
        } else {
            binding.layoutOrganizerStats.setVisibility(View.GONE);
        }
        
        // Get favorite count
        firebaseHelper.getUserFavorites(userId)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                int favoriteCount = querySnapshot.size();
                binding.textFavoritesCount.setText(String.valueOf(favoriteCount));
            });
    }
    
    private void setupListeners() {
        // Edit Profile
        binding.buttonEditProfile.setOnClickListener(v -> {
            showEditProfileDialog();
        });
        
        // My Events (for organizers)
        binding.cardMyEvents.setOnClickListener(v -> {
            if (currentUser.isOrganizer()) {
                // Intent intent = new Intent(this, MyEventsActivity.class);
                // startActivity(intent);
            }
        });
        
        // My Favorites
        binding.cardMyFavorites.setOnClickListener(v -> {
            // Intent intent = new Intent(this, FavoritesActivity.class);
            // startActivity(intent);
        });
        
        // Settings
        binding.cardSettings.setOnClickListener(v -> {
            // Open settings activity or dialog
        });
        
        // Logout
        binding.buttonLogout.setOnClickListener(v -> {
            showLogoutConfirmation();
        });
    }
    
    private void showEditProfileDialog() {
        // Create edit profile dialog
        Toast.makeText(this, "Edit profile feature coming soon", Toast.LENGTH_SHORT).show();
    }
    
    private void showLogoutConfirmation() {
        new MaterialAlertDialogBuilder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout", (dialog, which) -> logout())
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void logout() {
        sessionManager.clearSession();
        firebaseHelper.logout();
        
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
