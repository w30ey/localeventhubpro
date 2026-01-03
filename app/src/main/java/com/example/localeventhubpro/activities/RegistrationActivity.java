package com.example.localeventhubpro.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.localeventhubpro.AdminPanelActivity;
import com.example.localeventhubpro.LoginActivity;
import com.example.localeventhubpro.MainActivity;
import com.example.localeventhubpro.databinding.ActivityRegisterBinding;
import com.example.localeventhubpro.models.User;
import com.example.localeventhubpro.utils.FirebaseHelper;
import com.example.localeventhubpro.utils.SessionManager;
import com.google.android.material.snackbar.Snackbar;

import static com.example.localeventhubpro.utils.Constants.*;

public class RegistrationActivity extends AppCompatActivity {
    
    private ActivityRegisterBinding binding;
    private FirebaseHelper firebaseHelper;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        firebaseHelper = FirebaseHelper.getInstance(this);
        setupUI();
        setupListeners();
    }
    
    private void setupUI() {
        // Setup district spinner
        ArrayAdapter<String> districtAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, DISTRICTS);
        districtAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerDistrict.setAdapter(districtAdapter);
        
        // Setup role spinner
        String[] roles = {"Select Role", "User", "Organizer"};
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, roles);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerRole.setAdapter(roleAdapter);
        
        // Setup back button
        binding.buttonBack.setOnClickListener(v -> finish());
    }
    
    private void setupListeners() {
        binding.buttonRegister.setOnClickListener(v -> {
            if (validateForm()) {
                registerUser();
            }
        });
        
        binding.textLogin.setOnClickListener(v -> {
            finish(); // Go back to login
        });
    }
    
    private boolean validateForm() {
        boolean isValid = true;
        
        // Username validation
        if (TextUtils.isEmpty(binding.editUsername.getText())) {
            binding.textInputUsername.setError("Username is required");
            isValid = false;
        } else {
            binding.textInputUsername.setError(null);
        }
        
        // Email validation
        if (TextUtils.isEmpty(binding.editEmail.getText())) {
            binding.textInputEmail.setError("Email is required");
            isValid = false;
        } else if (!isValidEmail(binding.editEmail.getText().toString())) {
            binding.textInputEmail.setError("Enter a valid email");
            isValid = false;
        } else {
            binding.textInputEmail.setError(null);
        }
        
        // Password validation
        if (TextUtils.isEmpty(binding.editPassword.getText())) {
            binding.textInputPassword.setError("Password is required");
            isValid = false;
        } else if (binding.editPassword.getText().length() < 6) {
            binding.textInputPassword.setError("Password must be at least 6 characters");
            isValid = false;
        } else {
            binding.textInputPassword.setError(null);
        }
        
        // Confirm password
        if (TextUtils.isEmpty(binding.editConfirmPassword.getText())) {
            binding.textInputConfirmPassword.setError("Confirm password");
            isValid = false;
        } else if (!binding.editPassword.getText().toString()
                  .equals(binding.editConfirmPassword.getText().toString())) {
            binding.textInputConfirmPassword.setError("Passwords don't match");
            isValid = false;
        } else {
            binding.textInputConfirmPassword.setError(null);
        }
        
        // District validation
        if (binding.spinnerDistrict.getSelectedItemPosition() == 0) {
            Snackbar.make(binding.getRoot(), "Please select a district", Snackbar.LENGTH_SHORT).show();
            isValid = false;
        }
        
        // Role validation
        if (binding.spinnerRole.getSelectedItemPosition() == 0) {
            Snackbar.make(binding.getRoot(), "Please select a role", Snackbar.LENGTH_SHORT).show();
            isValid = false;
        }
        
        return isValid;
    }
    
    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    
    private void registerUser() {
        showLoading(true);
        
        String username = binding.editUsername.getText().toString();
        String email = binding.editEmail.getText().toString();
        String password = binding.editPassword.getText().toString();
        String district = binding.spinnerDistrict.getSelectedItem().toString();
        String role = binding.spinnerRole.getSelectedItem().toString().toLowerCase();
        
        firebaseHelper.registerUser(email, password, username, role, district, 
            new FirebaseHelper.OnAuthCompleteListener() {
                @Override
                public void onSuccess(User user) {
                    showLoading(false);
                    Toast.makeText(RegistrationActivity.this, 
                        "Registration successful!", Toast.LENGTH_SHORT).show();
                    
                    // Redirect based on role
                    redirectBasedOnRole(user);
                }
                
                @Override
                public void onError(String error) {
                    showLoading(false);
                    Snackbar.make(binding.getRoot(), 
                        "Registration failed: " + error, Snackbar.LENGTH_LONG).show();
                }
            });
    }
    
    private void redirectBasedOnRole(User user) {
        // Save user session
        SessionManager.getInstance(this).saveUser(user);
        
        Intent intent;
        if (user.isAdmin()) {
            intent = new Intent(this, AdminPanelActivity.class);
        } else if (user.isOrganizer()) {
            intent = new Intent(this, MainActivity.class);
            intent.putExtra(EXTRA_ROLE, "organizer");
        } else {
            intent = new Intent(this, MainActivity.class);
            intent.putExtra(EXTRA_ROLE, "user");
        }
        
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void showLoading(boolean show) {
        if (show) {
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.buttonRegister.setEnabled(false);
            binding.buttonRegister.setText("");
        } else {
            binding.progressBar.setVisibility(View.GONE);
            binding.buttonRegister.setEnabled(true);
            binding.buttonRegister.setText("Register");
        }
    }
}
