package com.example.moodmate;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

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
        // Apply theme before setContentView
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean("dark_mode", false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_input);


        LinearLayout happyCard = findViewById(R.id.cardHappy);
        LinearLayout sadCard = findViewById(R.id.cardSad);
        LinearLayout angryCard = findViewById(R.id.cardAngry);
        LinearLayout excitedCard = findViewById(R.id.cardExcited);
        LinearLayout tiredCard = findViewById(R.id.cardTired);
        LinearLayout calmCard = findViewById(R.id.cardCalm);
        LinearLayout anxiousCard = findViewById(R.id.cardAnxious);
        LinearLayout confidentCard = findViewById(R.id.cardConfident);
        LinearLayout lonelyCard = findViewById(R.id.cardLonely);
        LinearLayout gratefulCard = findViewById(R.id.cardGrateful);
        LinearLayout stressedCard = findViewById(R.id.cardStressed);
        LinearLayout contentCard = findViewById(R.id.cardContent);

        EditText moodReasonHappy = findViewById(R.id.moodReasonHappy);
        EditText moodReasonSad = findViewById(R.id.moodReasonSad);
        EditText moodReasonAngry = findViewById(R.id.moodReasonAngry);
        EditText moodReasonExcited = findViewById(R.id.moodReasonExcited);
        EditText moodReasonTired = findViewById(R.id.moodReasonTired);
        EditText moodReasonCalm = findViewById(R.id.moodReasonCalm);
        EditText moodReasonAnxious = findViewById(R.id.moodReasonAnxious);
        EditText moodReasonConfident = findViewById(R.id.moodReasonConfident);
        EditText moodReasonLonely = findViewById(R.id.moodReasonLonely);
        EditText moodReasonGrateful = findViewById(R.id.moodReasonGrateful);
        EditText moodReasonStressed = findViewById(R.id.moodReasonStressed);
        EditText moodReasonContent = findViewById(R.id.moodReasonContent);


        happyCard.setOnClickListener(v -> selectMood("Happy", happyCard, moodReasonHappy));
        sadCard.setOnClickListener(v -> selectMood("Sad", sadCard, moodReasonSad));
        angryCard.setOnClickListener(v -> selectMood("Angry", angryCard, moodReasonAngry));
        excitedCard.setOnClickListener(v -> selectMood("Excited", excitedCard, moodReasonExcited));
        tiredCard.setOnClickListener(v -> selectMood("Tired", tiredCard, moodReasonTired));
        calmCard.setOnClickListener(v -> selectMood("Calm", calmCard, moodReasonCalm));
        anxiousCard.setOnClickListener(v -> selectMood("Anxious", anxiousCard, moodReasonAnxious));
        confidentCard.setOnClickListener(v -> selectMood("Confident", confidentCard, moodReasonConfident));
        lonelyCard.setOnClickListener(v -> selectMood("Lonely", lonelyCard, moodReasonLonely));
        gratefulCard.setOnClickListener(v -> selectMood("Grateful", gratefulCard, moodReasonGrateful));
        stressedCard.setOnClickListener(v -> selectMood("Stressed", stressedCard, moodReasonStressed));
        contentCard.setOnClickListener(v -> selectMood("Content", contentCard, moodReasonContent));


        Button saveBtn = findViewById(R.id.btnSaveMood);
        saveBtn.setOnClickListener(v -> saveMood());
    }

    private void selectMood(String mood, LinearLayout card, EditText reasonField) {
        selectedMood = mood;
        selectedReason = reasonField;


        int selectedColor = getResources().getColor(R.color.selected_mood, null);
        int defaultColor = getResources().getColor(android.R.color.transparent, null);
        int defaultTextColor = getResources().getColor(android.R.color.black, null);
        int whiteTextColor = getResources().getColor(android.R.color.white, null);

        // Reset all card backgrounds
        findViewById(R.id.cardHappy).setBackgroundColor(defaultColor);
        findViewById(R.id.cardSad).setBackgroundColor(defaultColor);
        findViewById(R.id.cardAngry).setBackgroundColor(defaultColor);
        findViewById(R.id.cardExcited).setBackgroundColor(defaultColor);
        findViewById(R.id.cardTired).setBackgroundColor(defaultColor);
        findViewById(R.id.cardCalm).setBackgroundColor(defaultColor);
        findViewById(R.id.cardAnxious).setBackgroundColor(defaultColor);
        findViewById(R.id.cardConfident).setBackgroundColor(defaultColor);
        findViewById(R.id.cardLonely).setBackgroundColor(defaultColor);
        findViewById(R.id.cardGrateful).setBackgroundColor(defaultColor);
        findViewById(R.id.cardStressed).setBackgroundColor(defaultColor);
        findViewById(R.id.cardContent).setBackgroundColor(defaultColor);

        // Reset all text colors to default
        ((TextView) findViewById(R.id.moodLabelHappy)).setTextColor(0xFF26165c);
        ((TextView) findViewById(R.id.moodLabelSad)).setTextColor(0xFF26165c);
        ((TextView) findViewById(R.id.moodLabelAngry)).setTextColor(0xFF26165c);
        ((TextView) findViewById(R.id.moodLabelExcited)).setTextColor(0xFF26165c);
        ((TextView) findViewById(R.id.moodLabelTired)).setTextColor(0xFF26165c);
        ((TextView) findViewById(R.id.moodLabelCalm)).setTextColor(0xFF26165c);
        ((TextView) findViewById(R.id.moodLabelAnxious)).setTextColor(0xFF26165c);
        ((TextView) findViewById(R.id.moodLabelConfident)).setTextColor(0xFF26165c);
        ((TextView) findViewById(R.id.moodLabelLonely)).setTextColor(0xFF26165c);
        ((TextView) findViewById(R.id.moodLabelGrateful)).setTextColor(0xFF26165c);
        ((TextView) findViewById(R.id.moodLabelStressed)).setTextColor(0xFF26165c);
        ((TextView) findViewById(R.id.moodLabelContent)).setTextColor(0xFF26165c);

        // Set selected card background
        card.setBackgroundColor(selectedColor);

        // Set selected text color to white
        TextView selectedLabel = null;
        switch (mood) {
            case "Happy":
                selectedLabel = findViewById(R.id.moodLabelHappy);
                break;
            case "Sad":
                selectedLabel = findViewById(R.id.moodLabelSad);
                break;
            case "Angry":
                selectedLabel = findViewById(R.id.moodLabelAngry);
                break;
            case "Excited":
                selectedLabel = findViewById(R.id.moodLabelExcited);
                break;
            case "Tired":
                selectedLabel = findViewById(R.id.moodLabelTired);
                break;
            case "Calm":
                selectedLabel = findViewById(R.id.moodLabelCalm);
                break;
            case "Anxious":
                selectedLabel = findViewById(R.id.moodLabelAnxious);
                break;
            case "Confident":
                selectedLabel = findViewById(R.id.moodLabelConfident);
                break;
            case "Lonely":
                selectedLabel = findViewById(R.id.moodLabelLonely);
                break;
            case "Grateful":
                selectedLabel = findViewById(R.id.moodLabelGrateful);
                break;
            case "Stressed":
                selectedLabel = findViewById(R.id.moodLabelStressed);
                break;
            case "Content":
                selectedLabel = findViewById(R.id.moodLabelContent);
                break;
        }
        if (selectedLabel != null) {
            selectedLabel.setTextColor(whiteTextColor);
        }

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
