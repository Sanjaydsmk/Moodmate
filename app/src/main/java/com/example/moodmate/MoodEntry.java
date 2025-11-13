package com.example.moodmate;

public class MoodEntry {
    public String mood;
    public Long timestamp;

    public MoodEntry(String mood, Long timestamp) {
        this.mood = mood;
        this.timestamp = timestamp;
    }
}
