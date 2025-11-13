package com.example.moodmate;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MoodInputActivity extends AppCompatActivity {

    private String selectedMood = null;
    private EditText selectedReason = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_input);


        LinearLayout happyCard = findViewById(R.id.cardHappy);
        LinearLayout sadCard = findViewById(R.id.cardSad);
        LinearLayout angryCard = findViewById(R.id.cardAngry);
        LinearLayout excitedCard = findViewById(R.id.cardExcited);
        LinearLayout tiredCard = findViewById(R.id.cardTired);
        LinearLayout calmCard = findViewById(R.id.cardCalm);

        EditText moodReasonHappy = findViewById(R.id.moodReasonHappy);
        EditText moodReasonSad = findViewById(R.id.moodReasonSad);
        EditText moodReasonAngry = findViewById(R.id.moodReasonAngry);
        EditText moodReasonExcited = findViewById(R.id.moodReasonExcited);
        EditText moodReasonTired = findViewById(R.id.moodReasonTired);
        EditText moodReasonCalm = findViewById(R.id.moodReasonCalm);


        happyCard.setOnClickListener(v -> selectMood("Happy", happyCard, moodReasonHappy));
        sadCard.setOnClickListener(v -> selectMood("Sad", sadCard, moodReasonSad));
        angryCard.setOnClickListener(v -> selectMood("Angry", angryCard, moodReasonAngry));
        excitedCard.setOnClickListener(v -> selectMood("Excited", excitedCard, moodReasonExcited));
        tiredCard.setOnClickListener(v -> selectMood("Tired", tiredCard, moodReasonTired));
        calmCard.setOnClickListener(v -> selectMood("Calm", calmCard, moodReasonCalm));


        Button saveBtn = findViewById(R.id.btnSaveMood);
        saveBtn.setOnClickListener(v -> saveMood());
    }

    private void selectMood(String mood, LinearLayout card, EditText reasonField) {
        selectedMood = mood;
        selectedReason = reasonField;


        int selectedColor = getResources().getColor(R.color.selected_mood, null);
        int defaultColor = getResources().getColor(android.R.color.transparent, null);

        findViewById(R.id.cardHappy).setBackgroundColor(defaultColor);
        findViewById(R.id.cardSad).setBackgroundColor(defaultColor);
        findViewById(R.id.cardAngry).setBackgroundColor(defaultColor);
        findViewById(R.id.cardExcited).setBackgroundColor(defaultColor);
        findViewById(R.id.cardTired).setBackgroundColor(defaultColor);
        findViewById(R.id.cardCalm).setBackgroundColor(defaultColor);

        card.setBackgroundColor(selectedColor);


        reasonField.requestFocus();
    }

    private void saveMood() {
        if (selectedMood == null || selectedReason == null) {
            Toast.makeText(this, "Please select your mood.", Toast.LENGTH_SHORT).show();
            return;
        }

        String reason = selectedReason.getText().toString().trim();
        if (reason.isEmpty()) {
            Toast.makeText(this, "Please describe why you feel this way.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not signed in.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> moodData = new HashMap<>();
        moodData.put("mood", selectedMood);
        moodData.put("reason", reason);
        moodData.put("timestamp", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection("users")
                .document(user.getUid())
                .collection("moods")
                .add(moodData)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Mood saved!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to save mood.", Toast.LENGTH_SHORT).show();
                });
    }
}
