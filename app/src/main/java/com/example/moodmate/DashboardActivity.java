package com.example.moodmate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        TextView welcomeText = findViewById(R.id.welcomeText);
        TextView todaysMood = findViewById(R.id.todaysMood);
        MaterialButton btnAddMood = findViewById(R.id.btn_add_mood);
        MaterialButton btnViewHistory = findViewById(R.id.btn_view_history);
        MaterialButton btnQuotes = findViewById(R.id.btn_quotes);
        FloatingActionButton fabProfile = findViewById(R.id.fab_profile);
        FloatingActionButton fabSignOut = findViewById(R.id.fab_signout);


        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String userName = "MoodMate User";
        if (user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
            userName = user.getDisplayName();
        } else if (user != null && user.getEmail() != null) {
            userName = user.getEmail().split("@")[0];
            userName = userName.substring(0,1).toUpperCase() + userName.substring(1);
        }
        welcomeText.setText("Welcome, " + userName + "!");


        if (user != null) {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(user.getUid())
                    .collection("moods")
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(1)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            String mood = queryDocumentSnapshots.getDocuments().get(0).getString("mood");
                            todaysMood.setText(mood);
                        } else {
                            todaysMood.setText("No mood logged today!");
                        }
                    })
                    .addOnFailureListener(e -> {
                        todaysMood.setText("Could not fetch mood");
                    });
        } else {
            todaysMood.setText("Signin required");
        }

        btnAddMood.setOnClickListener(view ->
                startActivity(new Intent(DashboardActivity.this, MoodInputActivity.class)));

        btnViewHistory.setOnClickListener(view ->
                startActivity(new Intent(DashboardActivity.this, MoodHistoryActivity.class)));

        btnQuotes.setOnClickListener(view ->
                startActivity(new Intent(DashboardActivity.this, QuotesActivity.class)));

        fabProfile.setOnClickListener(view ->
                startActivity(new Intent(DashboardActivity.this, ProfileActivity.class)));

        fabSignOut.setOnClickListener(view -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
            finish();
        });
    }
}
