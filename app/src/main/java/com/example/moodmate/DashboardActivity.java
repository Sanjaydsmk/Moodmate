package com.example.moodmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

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
        setContentView(R.layout.activity_dashboard);

        TextView welcomeText = findViewById(R.id.welcomeText);
        TextView todaysMood = findViewById(R.id.todaysMood);
        ProgressBar moodProgressBar = findViewById(R.id.moodProgressBar);
        TextView moodPercentage = findViewById(R.id.moodPercentage);
        TextView moodStatus = findViewById(R.id.moodStatus);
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
                            if (mood != null) {
                                todaysMood.setText(mood);
                                updateMoodProgress(mood, moodProgressBar, moodPercentage, moodStatus);
                            } else {
                                todaysMood.setText("No mood logged today!");
                                resetMoodProgress(moodProgressBar, moodPercentage, moodStatus);
                            }
                        } else {
                            todaysMood.setText("No mood logged today!");
                            resetMoodProgress(moodProgressBar, moodPercentage, moodStatus);
                        }
                    })
                    .addOnFailureListener(e -> {
                        todaysMood.setText("Could not fetch mood");
                        resetMoodProgress(moodProgressBar, moodPercentage, moodStatus);
                    });
        } else {
            todaysMood.setText("Signin required");
            resetMoodProgress(moodProgressBar, moodPercentage, moodStatus);
        }

        btnAddMood.setOnClickListener(view ->
                startActivity(new Intent(DashboardActivity.this, MoodInputActivity.class)));

        btnViewHistory.setOnClickListener(view ->
                startActivity(new Intent(DashboardActivity.this, MoodHistoryActivity.class)));

        btnQuotes.setOnClickListener(view ->
                startActivity(new Intent(DashboardActivity.this, QuotesActivity.class)));

        MaterialButton btnAnalytics = findViewById(R.id.btn_analytics);
        btnAnalytics.setOnClickListener(view ->
                startActivity(new Intent(DashboardActivity.this, MoodAnalyticsActivity.class)));

        fabProfile.setOnClickListener(view ->
                startActivity(new Intent(DashboardActivity.this, ProfileActivity.class)));

        fabSignOut.setOnClickListener(view -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
            finish();
        });

        // Analyze personality based on mood history
        analyzePersonality(user);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh mood data when returning to dashboard
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            TextView todaysMood = findViewById(R.id.todaysMood);
            ProgressBar moodProgressBar = findViewById(R.id.moodProgressBar);
            TextView moodPercentage = findViewById(R.id.moodPercentage);
            TextView moodStatus = findViewById(R.id.moodStatus);

            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(user.getUid())
                    .collection("moods")
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(1)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            String mood = queryDocumentSnapshots.getDocuments().get(0).getString("mood");
                            if (mood != null) {
                                todaysMood.setText(mood);
                                updateMoodProgress(mood, moodProgressBar, moodPercentage, moodStatus);
                            } else {
                                todaysMood.setText("No mood logged today!");
                                resetMoodProgress(moodProgressBar, moodPercentage, moodStatus);
                            }
                        } else {
                            todaysMood.setText("No mood logged today!");
                            resetMoodProgress(moodProgressBar, moodPercentage, moodStatus);
                        }
                    })
                    .addOnFailureListener(e -> {
                        resetMoodProgress(moodProgressBar, moodPercentage, moodStatus);
                    });
            
            // Refresh personality analysis
            analyzePersonality(user);
        }
    }

    private void updateMoodProgress(String mood, ProgressBar progressBar, TextView percentage, TextView status) {
        int moodValue = 0;
        String statusText = "";

        if (mood != null) {
            String moodLower = mood.toLowerCase();
            
            // Assign mood values based on positivity/energy level (0-100)
            if (moodLower.contains("happy")) {
                moodValue = 95;
                statusText = "Excellent";
            } else if (moodLower.contains("excited")) {
                moodValue = 90;
                statusText = "Very Good";
            } else if (moodLower.contains("confident")) {
                moodValue = 85;
                statusText = "Great";
            } else if (moodLower.contains("grateful")) {
                moodValue = 88;
                statusText = "Excellent";
            } else if (moodLower.contains("content")) {
                moodValue = 80;
                statusText = "Good";
            } else if (moodLower.contains("calm")) {
                moodValue = 75;
                statusText = "Good";
            } else if (moodLower.contains("tired")) {
                moodValue = 45;
                statusText = "Low Energy";
            } else if (moodLower.contains("anxious")) {
                moodValue = 35;
                statusText = "Needs Support";
            } else if (moodLower.contains("stressed")) {
                moodValue = 25;
                statusText = "Needs Calm";
            } else if (moodLower.contains("sad")) {
                moodValue = 30;
                statusText = "Needs Support";
            } else if (moodLower.contains("lonely")) {
                moodValue = 35;
                statusText = "Needs Support";
            } else if (moodLower.contains("angry")) {
                moodValue = 20;
                statusText = "Needs Calm";
            } else {
                moodValue = 50;
                statusText = "Neutral";
            }
        }

        progressBar.setProgress(moodValue);
        percentage.setText(moodValue + "%");
        status.setText(statusText);
    }

    private void resetMoodProgress(ProgressBar progressBar, TextView percentage, TextView status) {
        progressBar.setProgress(0);
        percentage.setText("0%");
        status.setText("No mood logged");
    }

    private void analyzePersonality(FirebaseUser user) {
        TextView personalityType = findViewById(R.id.personalityType);
        TextView personalityDescription = findViewById(R.id.personalityDescription);
        TextView moodStats = findViewById(R.id.moodStats);

        if (user == null) {
            personalityType.setText("Sign in required");
            personalityDescription.setText("Please sign in to see your personality analysis.");
            moodStats.setText("");
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("users").document(user.getUid())
                .collection("moods")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        personalityType.setText("New User");
                        personalityDescription.setText("Start logging your moods to discover your personality profile. Your analysis will appear here as you track more moods!");
                        moodStats.setText("Log your first mood to get started!");
                        return;
                    }

                    // Count moods
                    Map<String, Integer> moodCounts = new HashMap<>();
                    int totalMoods = 0;
                    int happyCount = 0, excitedCount = 0, calmCount = 0;
                    int tiredCount = 0, sadCount = 0, angryCount = 0;
                    int anxiousCount = 0, confidentCount = 0, lonelyCount = 0;
                    int gratefulCount = 0, stressedCount = 0, contentCount = 0;

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String mood = doc.getString("mood");
                        if (mood != null) {
                            mood = mood.toLowerCase();
                            moodCounts.put(mood, moodCounts.getOrDefault(mood, 0) + 1);
                            totalMoods++;

                            if (mood.contains("happy")) happyCount++;
                            else if (mood.contains("excited")) excitedCount++;
                            else if (mood.contains("calm")) calmCount++;
                            else if (mood.contains("tired")) tiredCount++;
                            else if (mood.contains("sad")) sadCount++;
                            else if (mood.contains("angry")) angryCount++;
                            else if (mood.contains("anxious")) anxiousCount++;
                            else if (mood.contains("confident")) confidentCount++;
                            else if (mood.contains("lonely")) lonelyCount++;
                            else if (mood.contains("grateful")) gratefulCount++;
                            else if (mood.contains("stressed")) stressedCount++;
                            else if (mood.contains("content")) contentCount++;
                        }
                    }

                    // Calculate percentages
                    int positiveMoods = happyCount + excitedCount + confidentCount + gratefulCount;
                    int neutralMoods = calmCount + contentCount;
                    int negativeMoods = sadCount + angryCount + anxiousCount + lonelyCount + stressedCount;
                    int lowEnergyMoods = tiredCount;

                    double positivePercent = totalMoods > 0 ? (positiveMoods * 100.0 / totalMoods) : 0;
                    double neutralPercent = totalMoods > 0 ? (neutralMoods * 100.0 / totalMoods) : 0;
                    double negativePercent = totalMoods > 0 ? (negativeMoods * 100.0 / totalMoods) : 0;
                    double tiredPercent = totalMoods > 0 ? (lowEnergyMoods * 100.0 / totalMoods) : 0;

                    // Find most common mood
                    String mostCommonMood = "";
                    int maxCount = 0;
                    for (Map.Entry<String, Integer> entry : moodCounts.entrySet()) {
                        if (entry.getValue() > maxCount) {
                            maxCount = entry.getValue();
                            mostCommonMood = entry.getKey();
                        }
                    }

                    // Determine personality type
                    String personality = determinePersonalityType(positivePercent, neutralPercent, negativePercent, 
                            tiredPercent, happyCount, excitedCount, calmCount, tiredCount, sadCount, angryCount, 
                            anxiousCount, confidentCount, lonelyCount, gratefulCount, stressedCount, contentCount, totalMoods, mostCommonMood);
                    String description = getPersonalityDescription(personality, positivePercent, negativePercent, totalMoods);
                    String stats = "Based on " + totalMoods + " mood entries • Most common: " + capitalizeFirst(mostCommonMood);

                    personalityType.setText(personality);
                    personalityDescription.setText(description);
                    moodStats.setText(stats);
                })
                .addOnFailureListener(e -> {
                    personalityType.setText("Analysis unavailable");
                    personalityDescription.setText("Could not analyze your mood history. Please try again later.");
                    moodStats.setText("");
                });
    }

    private String determinePersonalityType(double positivePercent, double neutralPercent, double negativePercent,
                                            double tiredPercent, int happyCount, int excitedCount, int calmCount,
                                            int tiredCount, int sadCount, int angryCount, int anxiousCount, 
                                            int confidentCount, int lonelyCount, int gratefulCount, int stressedCount, 
                                            int contentCount, int totalMoods, String mostCommonMood) {
        
        // Optimist - Mostly happy and excited
        if (positivePercent >= 60) {
            if (happyCount > excitedCount) {
                return "The Optimist 🌟";
            } else {
                return "The Enthusiast ⚡";
            }
        }
        
        // Balanced - Good mix of positive and calm
        if (positivePercent >= 40 && neutralPercent >= 25 && negativePercent < 25) {
            return "The Balanced Soul ⚖️";
        }
        
        // Calm/Content - Mostly calm or content
        if ((calmCount + contentCount) * 100.0 / totalMoods >= 40) {
            if (contentCount > calmCount) {
                return "The Contented Soul 😌";
            }
            return "The Reflective Mind 🧘";
        }
        
        // Struggling - High negative moods
        if (negativePercent >= 40) {
            if (sadCount > angryCount) {
                return "The Sensitive Heart 💙";
            } else {
                return "The Passionate Soul 🔥";
            }
        }
        
        // Low Energy - Mostly tired
        if (tiredPercent >= 40) {
            return "The Gentle Spirit 🌙";
        }
        
        // Emotional/Volatile - Mixed with variety
        if (totalMoods >= 10) {
            int uniqueMoods = 0;
            if (happyCount > 0) uniqueMoods++;
            if (excitedCount > 0) uniqueMoods++;
            if (calmCount > 0) uniqueMoods++;
            if (tiredCount > 0) uniqueMoods++;
            if (sadCount > 0) uniqueMoods++;
            if (angryCount > 0) uniqueMoods++;
            if (anxiousCount > 0) uniqueMoods++;
            if (confidentCount > 0) uniqueMoods++;
            if (lonelyCount > 0) uniqueMoods++;
            if (gratefulCount > 0) uniqueMoods++;
            if (stressedCount > 0) uniqueMoods++;
            if (contentCount > 0) uniqueMoods++;
            
            if (uniqueMoods >= 7) {
                return "The Dynamic Explorer 🎭";
            }
        }
        
        // Steady - Consistent with one dominant mood
        if (mostCommonMood != null && !mostCommonMood.isEmpty()) {
            int dominantCount = 0;
            for (int count : new int[]{happyCount, excitedCount, calmCount, tiredCount, sadCount, angryCount,
                    anxiousCount, confidentCount, lonelyCount, gratefulCount, stressedCount, contentCount}) {
                dominantCount = Math.max(dominantCount, count);
            }
            if (dominantCount * 100.0 / totalMoods >= 50) {
                if (mostCommonMood.contains("happy")) return "The Joyful Spirit 😊";
                if (mostCommonMood.contains("calm")) return "The Zen Master 🕉️";
                if (mostCommonMood.contains("content")) return "The Contented Soul 😌";
                if (mostCommonMood.contains("grateful")) return "The Grateful Heart 🙏";
                if (mostCommonMood.contains("confident")) return "The Confident One 💪";
                if (mostCommonMood.contains("tired")) return "The Restful Soul 💤";
                return "The Consistent One 📊";
            }
        }
        
        // Default based on most common
        if (mostCommonMood.contains("happy")) return "The Optimist 🌟";
        if (mostCommonMood.contains("excited")) return "The Enthusiast ⚡";
        if (mostCommonMood.contains("calm")) return "The Reflective Mind 🧘";
        if (mostCommonMood.contains("content")) return "The Contented Soul 😌";
        if (mostCommonMood.contains("grateful")) return "The Grateful Heart 🙏";
        if (mostCommonMood.contains("confident")) return "The Confident One 💪";
        if (mostCommonMood.contains("tired")) return "The Gentle Spirit 🌙";
        if (mostCommonMood.contains("sad")) return "The Sensitive Heart 💙";
        if (mostCommonMood.contains("lonely")) return "The Solitary Soul 🌙";
        if (mostCommonMood.contains("anxious")) return "The Worried Mind 😰";
        if (mostCommonMood.contains("stressed")) return "The Overwhelmed One 😓";
        if (mostCommonMood.contains("angry")) return "The Passionate Soul 🔥";
        
        return "The Explorer 🎯";
    }

    private String getPersonalityDescription(String personality, double positivePercent, double negativePercent, int totalMoods) {
        switch (personality) {
            case "The Optimist 🌟":
                return "You radiate positivity and see the bright side of life! Your mood patterns show that happiness is a regular part of your emotional landscape. You have a natural ability to find joy in everyday moments and maintain an upbeat outlook. Keep spreading that positive energy!";
            
            case "The Enthusiast ⚡":
                return "You're full of energy and excitement! Your mood history reveals a vibrant, dynamic personality that approaches life with passion and enthusiasm. You thrive on new experiences and bring infectious energy to everything you do. Channel this enthusiasm into your goals!";
            
            case "The Balanced Soul ⚖️":
                return "You maintain a wonderful emotional equilibrium! Your moods show a healthy balance between positive experiences and calm reflection. You have a steady, grounded approach to life, neither too high nor too low. This balance is a sign of emotional maturity and wisdom.";
            
            case "The Reflective Mind 🧘":
                return "You value peace and inner tranquility. Your mood patterns reflect someone who appreciates calm moments and thoughtful reflection. You likely have a strong sense of self-awareness and enjoy moments of quiet contemplation. This mindfulness is a gift!";
            
            case "The Sensitive Heart 💙":
                return "You experience emotions deeply and authentically. Your mood history shows you're in touch with your feelings, including moments of sadness. This sensitivity allows you to empathize with others and appreciate the full spectrum of human experience. Remember, it's okay to feel deeply.";
            
            case "The Passionate Soul 🔥":
                return "You feel emotions intensely and express yourself with passion! Your mood patterns show you don't shy away from strong feelings, including anger. This intensity means you care deeply about things that matter. Learning to channel this passion constructively can be powerful.";
            
            case "The Gentle Spirit 🌙":
                return "You tend toward calm, low-energy moods. Your mood history suggests you value rest and tranquility. This isn't a weakness—you might simply need more downtime than others, or you're going through a period that requires more rest. Listen to what your body and mind need.";
            
            case "The Dynamic Explorer 🎭":
                return "You're emotionally versatile! Your mood history shows a rich variety of emotional experiences. You don't fit into one box—you're adaptable and experience the full range of human emotions. This versatility makes you empathetic and understanding of others' feelings.";
            
            case "The Joyful Spirit 😊":
                return "Happiness is your default! You consistently return to joy, showing resilience and a positive mindset. Even when other emotions arise, you have a natural tendency toward happiness. This is a wonderful trait that brightens your own life and those around you.";
            
            case "The Zen Master 🕉️":
                return "Calm is your superpower! You've cultivated a state of peace and tranquility that shows in your mood patterns. You handle life's ups and downs with equanimity and don't let emotions overwhelm you. This inner peace is something many aspire to achieve.";
            
            case "The Restful Soul 💤":
                return "Rest and recovery are important to you. Your mood patterns suggest you may be going through a busy period or need more downtime. Remember, taking care of yourself isn't selfish—it's essential. Make sure you're getting enough sleep and relaxation.";
            
            case "The Consistent One 📊":
                return "You have a steady, predictable emotional pattern. This consistency shows emotional stability and reliability. People can count on you to be steady, and you likely handle stress in a measured way. This predictability is a strength in an unpredictable world.";
            
            case "The Contented Soul 😌":
                return "You've found a beautiful state of contentment! Your mood patterns show you appreciate the present moment and feel satisfied with where you are in life. This sense of peace and fulfillment is rare and valuable. You understand that true happiness often comes from within.";
            
            case "The Grateful Heart 🙏":
                return "Gratitude flows through you! Your mood patterns reveal someone who regularly experiences and expresses thankfulness. You have a special ability to recognize the good in your life, even during challenging times. This gratitude mindset enriches your life and those around you.";
            
            case "The Confident One 💪":
                return "You radiate self-assurance! Your mood history shows strong confidence in yourself and your abilities. You trust your judgment and move through life with self-belief. This confidence helps you face challenges and pursue your goals with determination.";
            
            case "The Solitary Soul 🌙":
                return "You often experience feelings of loneliness. Your mood patterns show you may be seeking deeper connections or going through a period of isolation. Remember that it's okay to reach out for support, and that many people feel lonely at times. Connection is possible.";
            
            case "The Worried Mind 😰":
                return "You tend to experience anxiety and worry. Your mood patterns show you may struggle with anxious thoughts and feelings. Remember that anxiety is manageable—consider techniques like deep breathing, mindfulness, or seeking support. You're not alone in this.";
            
            case "The Overwhelmed One 😓":
                return "You often feel stressed and overwhelmed. Your mood history suggests you may be dealing with high demands or pressure. It's important to practice self-care, break tasks into smaller steps, and remember that it's okay to ask for help. Take time to rest and recharge.";
            
            default:
                return "You're still discovering your emotional patterns! As you log more moods, we'll be able to provide a more detailed personality profile. Keep tracking your emotions to unlock insights about yourself.";
        }
    }

    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
