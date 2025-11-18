package com.example.moodmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LoginActivity extends AppCompatActivity implements ProfileAdapter.ProfileClickListener {

    private EditText emailInput, passwordInput;
    private Button loginButton, gotoRegisterButton;
    private FirebaseAuth auth;

    private RecyclerView recyclerProfiles;
    private ProfileAdapter profileAdapter;
    private List<ProfileUser> savedAccounts;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        // Apply theme before setContentView
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean("dark_mode", false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.loginEmail);
        passwordInput = findViewById(R.id.loginPassword);
        loginButton = findViewById(R.id.loginBtn);
        gotoRegisterButton = findViewById(R.id.gotoRegisterBtn);
        recyclerProfiles = findViewById(R.id.recyclerProfiles);

        loginButton.setOnClickListener(v -> doLogin());
        gotoRegisterButton.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        loadProfiles();
        setupProfilesRecycler();
    }

    private void loadProfiles() {
        SharedPreferences prefs = getSharedPreferences("user_profiles", MODE_PRIVATE);
        String saved = prefs.getString("accounts", "");
        savedAccounts = new ArrayList<>();
        if (!saved.isEmpty()) {
            String[] accounts = saved.split(";");
            for (String acc : accounts) {
                if (!acc.isEmpty() && acc.contains(",")) {
                    String[] parts = acc.split(",", 2);
                    savedAccounts.add(new ProfileUser(parts[0], parts[1]));
                }
            }
        }
    }

    private void saveUserProfile(String email, String displayName) {
        SharedPreferences prefs = getSharedPreferences("user_profiles", MODE_PRIVATE);
        String savedUsers = prefs.getString("accounts", "");
        String userString = email + "," + displayName;
        if (!savedUsers.contains(userString + ";")) {
            savedUsers += userString + ";";
            prefs.edit().putString("accounts", savedUsers).apply();
            profileAdapter.notifyDataSetChanged();
        }
    }

    private void setupProfilesRecycler() {
        recyclerProfiles.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        profileAdapter = new ProfileAdapter(savedAccounts, this);
        recyclerProfiles.setAdapter(profileAdapter);
    }

    private void doLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        String displayName = (user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty())
                                ? user.getDisplayName()
                                : (user != null ? user.getEmail().split("@")[0] : email);
                        saveUserProfile(email, displayName);
                        Toast.makeText(this, "Login Success", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Login Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    public void onProfileClick(ProfileUser userProfile) {
        emailInput.setText(userProfile.email);
        passwordInput.requestFocus();
    }
}
