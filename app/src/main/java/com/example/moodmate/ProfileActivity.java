package com.example.moodmate;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide; // Ensure Glide is in your build.gradle
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        ImageView profilePic = findViewById(R.id.profileImage);
        TextView userNameView = findViewById(R.id.profileUserName);
        TextView emailView = findViewById(R.id.profileEmail);
        Button closeBtn = findViewById(R.id.profileCloseBtn);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            if (user.getPhotoUrl() != null) {
                Glide.with(this)
                        .load(user.getPhotoUrl())
                        .placeholder(R.drawable.ic_person)
                        .circleCrop()
                        .into(profilePic);
            } else {
                profilePic.setImageResource(R.drawable.ic_person);
            }
            userNameView.setText(user.getDisplayName() != null ? user.getDisplayName() : "No Name");
            emailView.setText(user.getEmail());
        }

        closeBtn.setOnClickListener(v -> finish());
    }
}
