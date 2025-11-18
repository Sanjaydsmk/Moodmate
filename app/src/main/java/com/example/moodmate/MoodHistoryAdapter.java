package com.example.moodmate;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MoodHistoryAdapter extends RecyclerView.Adapter<MoodHistoryAdapter.ViewHolder> {

    private final List<MoodEntry> moods;

    public MoodHistoryAdapter(List<MoodEntry> moods) {
        this.moods = moods;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mood_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MoodEntry entry = moods.get(position);
        holder.moodText.setText(entry.mood);
        holder.dateText.setText(formatTimestamp(entry.timestamp));
        
        // Display reason if available
        if (entry.reason != null && !entry.reason.trim().isEmpty()) {
            holder.reasonText.setText(entry.reason);
            holder.reasonText.setVisibility(View.VISIBLE);
        } else {
            holder.reasonText.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return moods.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView moodText, dateText, reasonText;
        ViewHolder(View view) {
            super(view);
            moodText = view.findViewById(R.id.moodItemText);
            dateText = view.findViewById(R.id.moodDateText);
            reasonText = view.findViewById(R.id.moodReasonText);
        }
    }

    private String formatTimestamp(Long ts) {
        if (ts == null) return "";
        Date date = new Date(ts);
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault());
        return sdf.format(date);
    }
}
