package com.example.moodmate;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.Random;

public class QuotesActivity extends AppCompatActivity {

    private TextView quoteText;
    private TextView moodIndicator;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private Random random;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quotes);

        quoteText = findViewById(R.id.quoteText);
        moodIndicator = findViewById(R.id.moodIndicator);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        random = new Random();

        if (quoteText == null) {
            throw new RuntimeException("quoteText view not found in layout");
        }
        if (moodIndicator == null) {
            throw new RuntimeException("moodIndicator view not found in layout");
        }


        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            db.collection("users").document(uid).collection("moods")
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(1)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        String mood = null;
                        if (!queryDocumentSnapshots.isEmpty()) {
                            mood = queryDocumentSnapshots.getDocuments().get(0).getString("mood");
                        }
                        displayQuote(mood);
                    })
                    .addOnFailureListener(e -> {
                        displayQuote(null);
                    });
        } else {
            displayQuote(null);
        }
    }


    private void displayQuote(String mood) {
        if (quoteText != null) {
            quoteText.setText(getQuote(mood));
        }
        
        if (moodIndicator != null) {
            if (mood != null && !mood.isEmpty()) {
                moodIndicator.setText("Based on your " + mood.toLowerCase() + " mood");
                moodIndicator.setVisibility(android.view.View.VISIBLE);
            } else {
                moodIndicator.setVisibility(android.view.View.GONE);
            }
        }
    }


    private String getQuote(String mood) {
        String[] quotes;
        
        if (mood == null) {

            quotes = new String[]{
                "Keep going forward—you're doing great!",
                "Every journey begins with a single step.",
                "You are capable of amazing things.",
                "Believe in yourself and all that you are.",
                "Today is a new beginning."
            };
        } else {
            switch (mood) {
                case "Happy":
                    quotes = new String[]{
                        "Keep sharing your sunshine!",
                        "Happiness is not something ready made. It comes from your own actions.",
                        "The secret of happiness is to find a congenial work.",
                        "Happiness is a choice, and you've chosen it!",
                        "Your smile can brighten someone's day, including your own.",
                        "Joy is the simplest form of gratitude.",
                        "Happiness is found when you stop comparing yourself to others.",
                        "Keep that positive energy flowing!",
                        "Your happiness is contagious—spread it around!"
                    };
                    break;
                    
                case "Sad":
                    quotes = new String[]{
                        "Every day may not be good... but there's something good in every day.",
                        "This too shall pass. You're stronger than you think.",
                        "It's okay to feel sad. Your feelings are valid.",
                        "Even the darkest night will end and the sun will rise.",
                        "You don't have to be happy all the time. It's okay to feel.",
                        "Sometimes the clouds must come before the rainbow.",
                        "Your sadness doesn't define you—it's just a moment in time.",
                        "Healing takes time, and that's perfectly okay.",
                        "Remember: after rain comes sunshine."
                    };
                    break;
                    
                case "Angry":
                    quotes = new String[]{
                        "Breathe in peace, exhale stress.",
                        "Anger is temporary. Don't let it control you.",
                        "Take a deep breath. You have the power to choose your response.",
                        "Sometimes the best response is to pause and reflect.",
                        "Your calm mind is your strongest weapon.",
                        "Channel your energy into something positive.",
                        "It's okay to feel angry, but choose how you respond.",
                        "Let go of what you cannot control.",
                        "Forgiveness is a gift you give yourself."
                    };
                    break;
                    
                case "Excited":
                    quotes = new String[]{
                        "Let this excitement move you forward!",
                        "Channel this energy into making amazing things happen!",
                        "Your enthusiasm is your superpower—use it wisely!",
                        "Excitement is the fuel for great achievements.",
                        "Harness this feeling and turn it into action!",
                        "This is your moment—make it count!",
                        "Your excitement is contagious—share it with the world!",
                        "Great things happen when passion meets opportunity.",
                        "Let your excitement drive you toward your goals!"
                    };
                    break;
                    
                case "Tired":
                    quotes = new String[]{
                        "Rest is not giving up. It's preparing for tomorrow.",
                        "It's okay to slow down and take care of yourself.",
                        "Even the strongest need to recharge.",
                        "Taking a break is a form of self-care.",
                        "Your body needs rest—listen to it.",
                        "Rest now so you can conquer tomorrow.",
                        "Taking time to rest is productive.",
                        "You've earned this moment of peace.",
                        "Remember: rest is productive too."
                    };
                    break;
                    
                case "Calm":
                    quotes = new String[]{
                        "Serenity fuels strong decisions.",
                        "In the quiet moments, clarity emerges.",
                        "Peace is not the absence of chaos, but finding calm within it.",
                        "Your calm presence is a gift to yourself and others.",
                        "Stay centered, stay peaceful, stay strong.",
                        "Calm waters run deep—just like you.",
                        "This peaceful state is where great ideas are born.",
                        "Cherish these moments of tranquility.",
                        "Your inner peace is your greatest strength."
                    };
                    break;
                    
                default:
                    quotes = new String[]{
                        "Keep going forward—you're doing great!",
                        "Every day is a fresh start.",
                        "You are stronger than you know.",
                        "Trust the process and believe in yourself.",
                        "Your journey is unique and valuable."
                    };
                    break;
            }
        }
        

        int randomIndex = random.nextInt(quotes.length);
        return quotes[randomIndex];
    }
}
