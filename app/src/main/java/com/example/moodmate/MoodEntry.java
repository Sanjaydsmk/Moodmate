package com.example.moodmate;

public class MoodEntry {
    public String mood;
    public Long timestamp;
    public String reason;

    public MoodEntry(String mood, Long timestamp) {
        this.mood = mood;
        this.timestamp = timestamp;
        this.reason = "";
    }

    public MoodEntry(String mood, Long timestamp, String reason) {
        this.mood = mood;
        this.timestamp = timestamp;
        this.reason = reason != null ? reason : "";
    }
}
