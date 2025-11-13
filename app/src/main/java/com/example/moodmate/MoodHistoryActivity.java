package com.example.moodmate;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MoodHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MoodHistoryAdapter adapter;
    private List<MoodEntry> moodEntries = new ArrayList<>();
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_history);

        recyclerView = findViewById(R.id.recyclerHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MoodHistoryAdapter(moodEntries);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        db.collection("users").document(auth.getCurrentUser().getUid())
                .collection("moods")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (snapshots != null) {
                        moodEntries.clear();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            String mood = doc.getString("mood");
                            Long timestamp = doc.getLong("timestamp");
                            moodEntries.add(new MoodEntry(mood, timestamp));
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}
