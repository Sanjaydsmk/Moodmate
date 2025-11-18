package com.example.moodmate;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MoodAnalyticsActivity extends AppCompatActivity {

    private MaterialButton btnDaily, btnWeekly, btnMonthly;
    private BarChart barChart;
    private LineChart lineChart;
    private PieChart pieChart;
    private TextView analyticsTitle, summaryText;
    private String currentView = "daily"; // daily, weekly, monthly

    private FirebaseFirestore db;
    private FirebaseUser user;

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
        setContentView(R.layout.activity_mood_analytics);

        db = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please sign in to view analytics", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();
        setupButtons();
        setupCharts();
        loadAnalytics("daily");
    }

    private void initializeViews() {
        btnDaily = findViewById(R.id.btnDaily);
        btnWeekly = findViewById(R.id.btnWeekly);
        btnMonthly = findViewById(R.id.btnMonthly);
        barChart = findViewById(R.id.barChart);
        lineChart = findViewById(R.id.lineChart);
        pieChart = findViewById(R.id.pieChart);
        analyticsTitle = findViewById(R.id.analyticsTitle);
        summaryText = findViewById(R.id.summaryText);

        MaterialButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupButtons() {
        btnDaily.setOnClickListener(v -> {
            currentView = "daily";
            updateButtonStates();
            loadAnalytics("daily");
        });

        btnWeekly.setOnClickListener(v -> {
            currentView = "weekly";
            updateButtonStates();
            loadAnalytics("weekly");
        });

        btnMonthly.setOnClickListener(v -> {
            currentView = "monthly";
            updateButtonStates();
            loadAnalytics("monthly");
        });

        updateButtonStates();
    }

    private void updateButtonStates() {
        int selectedColor = getResources().getColor(android.R.color.white, null);
        int unselectedColor = Color.parseColor("#E1BEE7");
        int selectedTextColor = Color.parseColor("#9333EA");
        int unselectedTextColor = Color.parseColor("#666666");

        btnDaily.setBackgroundColor(currentView.equals("daily") ? selectedColor : unselectedColor);
        btnDaily.setTextColor(currentView.equals("daily") ? selectedTextColor : unselectedTextColor);

        btnWeekly.setBackgroundColor(currentView.equals("weekly") ? selectedColor : unselectedColor);
        btnWeekly.setTextColor(currentView.equals("weekly") ? selectedTextColor : unselectedTextColor);

        btnMonthly.setBackgroundColor(currentView.equals("monthly") ? selectedColor : unselectedColor);
        btnMonthly.setTextColor(currentView.equals("monthly") ? selectedTextColor : unselectedTextColor);
    }

    private void setupCharts() {
        // Bar Chart Setup
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.getLegend().setEnabled(false);
        barChart.setTouchEnabled(true);
        barChart.setDragEnabled(true);
        barChart.setScaleEnabled(true);
        barChart.setPinchZoom(true);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.parseColor("#666666"));
        xAxis.setTextSize(10f);

        YAxis leftAxis = barChart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#E0E0E0"));
        leftAxis.setTextColor(Color.parseColor("#666666"));
        leftAxis.setAxisMinimum(0f);

        barChart.getAxisRight().setEnabled(false);

        // Line Chart Setup
        lineChart.getDescription().setEnabled(false);
        lineChart.setDrawGridBackground(false);
        lineChart.getLegend().setEnabled(false);
        lineChart.setTouchEnabled(true);
        lineChart.setDragEnabled(true);
        lineChart.setScaleEnabled(true);
        lineChart.setPinchZoom(true);

        XAxis lineXAxis = lineChart.getXAxis();
        lineXAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        lineXAxis.setDrawGridLines(false);
        lineXAxis.setGranularity(1f);
        lineXAxis.setTextColor(Color.parseColor("#666666"));
        lineXAxis.setTextSize(10f);

        YAxis lineLeftAxis = lineChart.getAxisLeft();
        lineLeftAxis.setDrawGridLines(true);
        lineLeftAxis.setGridColor(Color.parseColor("#E0E0E0"));
        lineLeftAxis.setTextColor(Color.parseColor("#666666"));
        lineLeftAxis.setAxisMinimum(0f);

        lineChart.getAxisRight().setEnabled(false);

        // Pie Chart Setup
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setTransparentCircleColor(Color.WHITE);
        pieChart.setTransparentCircleAlpha(110);
        pieChart.setHoleRadius(58f);
        pieChart.setTransparentCircleRadius(61f);
        pieChart.setDrawCenterText(true);
        pieChart.setRotationAngle(0);
        pieChart.setRotationEnabled(true);
        pieChart.setHighlightPerTapEnabled(true);
        pieChart.getLegend().setEnabled(true);
        pieChart.getLegend().setTextColor(Color.parseColor("#666666"));
        pieChart.getLegend().setTextSize(12f);
    }

    private void loadAnalytics(String period) {
        analyticsTitle.setText(period.substring(0, 1).toUpperCase() + period.substring(1) + " Mood Analytics");

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        long endTime = calendar.getTimeInMillis();
        long startTime;

        switch (period) {
            case "daily":
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                startTime = calendar.getTimeInMillis();
                break;
            case "weekly":
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                calendar.add(Calendar.DAY_OF_YEAR, -7);
                startTime = calendar.getTimeInMillis();
                break;
            case "monthly":
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                calendar.add(Calendar.MONTH, -1);
                startTime = calendar.getTimeInMillis();
                break;
            default:
                startTime = endTime;
        }

        db.collection("users").document(user.getUid())
                .collection("moods")
                .whereGreaterThanOrEqualTo("timestamp", startTime)
                .whereLessThanOrEqualTo("timestamp", endTime)
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        showEmptyState();
                        return;
                    }

                    List<MoodEntry> moods = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String mood = doc.getString("mood");
                        Long timestamp = doc.getLong("timestamp");
                        if (mood != null && timestamp != null) {
                            moods.add(new MoodEntry(mood, timestamp));
                        }
                    }

                    updateCharts(moods, period);
                    updateSummary(moods, period);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load analytics: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    showEmptyState();
                });
    }

    private void updateCharts(List<MoodEntry> moods, String period) {
        updateBarChart(moods, period);
        updateLineChart(moods, period);
        updatePieChart(moods);
    }

    private void updateBarChart(List<MoodEntry> moods, String period) {
        Map<String, Integer> moodCounts = new HashMap<>();
        for (MoodEntry entry : moods) {
            String mood = entry.mood.toLowerCase();
            moodCounts.put(mood, moodCounts.getOrDefault(mood, 0) + 1);
        }

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;

        // Order moods for better visualization
        String[] moodOrder = {"happy", "excited", "confident", "grateful", "content", "calm",
                "tired", "anxious", "stressed", "sad", "lonely", "angry"};

        for (String mood : moodOrder) {
            if (moodCounts.containsKey(mood)) {
                entries.add(new BarEntry(index, moodCounts.get(mood)));
                labels.add(capitalizeFirst(mood));
                index++;
            }
        }

        if (entries.isEmpty()) {
            barChart.setData(null);
            barChart.invalidate();
            return;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Mood Frequency");
        dataSet.setColors(getMoodColors(labels));
        dataSet.setValueTextColor(Color.parseColor("#666666"));
        dataSet.setValueTextSize(10f);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf((int) value);
            }
        });

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);
        barChart.setData(barData);
        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        barChart.getXAxis().setLabelRotationAngle(-45);
        barChart.invalidate();
    }

    private void updateLineChart(List<MoodEntry> moods, String period) {
        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        SimpleDateFormat dateFormat;
        Calendar calendar = Calendar.getInstance();

        switch (period) {
            case "daily":
                dateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                break;
            case "weekly":
                dateFormat = new SimpleDateFormat("EEE", Locale.getDefault());
                break;
            case "monthly":
                dateFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
                break;
            default:
                dateFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
        }

        Map<String, Float> moodValues = new HashMap<>();
        Map<String, Integer> moodCounts = new HashMap<>();

        for (MoodEntry entry : moods) {
            Date date = new Date(entry.timestamp);
            String dateKey;
            
            if (period.equals("weekly")) {
                calendar.setTime(date);
                dateKey = new SimpleDateFormat("EEE", Locale.getDefault()).format(date);
            } else if (period.equals("monthly")) {
                calendar.setTime(date);
                dateKey = new SimpleDateFormat("MMM dd", Locale.getDefault()).format(date);
            } else {
                dateKey = dateFormat.format(date);
            }
            
            String mood = entry.mood.toLowerCase();
            float moodValue = getMoodValue(mood);

            if (!moodValues.containsKey(dateKey)) {
                moodValues.put(dateKey, 0f);
                moodCounts.put(dateKey, 0);
            }
            moodValues.put(dateKey, moodValues.get(dateKey) + moodValue);
            moodCounts.put(dateKey, moodCounts.get(dateKey) + 1);
        }

        // Sort by date for proper ordering
        List<Map.Entry<String, Float>> sortedEntries = new ArrayList<>(moodValues.entrySet());
        if (period.equals("weekly")) {
            // Sort weekdays in order
            String[] weekDays = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
            sortedEntries.sort((e1, e2) -> {
                int index1 = -1, index2 = -1;
                for (int i = 0; i < weekDays.length; i++) {
                    if (e1.getKey().startsWith(weekDays[i])) index1 = i;
                    if (e2.getKey().startsWith(weekDays[i])) index2 = i;
                }
                if (index1 != -1 && index2 != -1) return Integer.compare(index1, index2);
                return e1.getKey().compareTo(e2.getKey());
            });
        } else {
            sortedEntries.sort((e1, e2) -> {
                try {
                    Date d1 = dateFormat.parse(e1.getKey());
                    Date d2 = dateFormat.parse(e2.getKey());
                    if (d1 != null && d2 != null) {
                        return d1.compareTo(d2);
                    }
                } catch (Exception e) {
                    // If parsing fails, compare strings
                }
                return e1.getKey().compareTo(e2.getKey());
            });
        }

        int index = 0;
        for (Map.Entry<String, Float> entry : sortedEntries) {
            float avgValue = entry.getValue() / moodCounts.get(entry.getKey());
            entries.add(new Entry(index, avgValue));
            labels.add(entry.getKey());
            index++;
        }

        if (entries.isEmpty()) {
            lineChart.setData(null);
            lineChart.invalidate();
            return;
        }

        LineDataSet dataSet = new LineDataSet(entries, "Average Mood");
        dataSet.setColor(Color.parseColor("#9333EA"));
        dataSet.setCircleColor(Color.parseColor("#9333EA"));
        dataSet.setLineWidth(3f);
        dataSet.setCircleRadius(5f);
        dataSet.setDrawCircleHole(false);
        dataSet.setValueTextColor(Color.parseColor("#666666"));
        dataSet.setValueTextSize(10f);
        dataSet.setFillColor(Color.parseColor("#E1BEE7"));
        dataSet.setFillAlpha(100);
        dataSet.setDrawFilled(true);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format(Locale.getDefault(), "%.0f", value);
            }
        });

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        lineChart.getXAxis().setLabelRotationAngle(-45);
        lineChart.invalidate();
    }

    private void updatePieChart(List<MoodEntry> moods) {
        Map<String, Integer> moodCounts = new HashMap<>();
        for (MoodEntry entry : moods) {
            String mood = entry.mood.toLowerCase();
            moodCounts.put(mood, moodCounts.getOrDefault(mood, 0) + 1);
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : moodCounts.entrySet()) {
            if (entry.getValue() > 0) {
                entries.add(new PieEntry(entry.getValue(), capitalizeFirst(entry.getKey())));
            }
        }

        if (entries.isEmpty()) {
            pieChart.setData(null);
            pieChart.invalidate();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(getMoodColorsForPie(moodCounts.keySet().toArray(new String[0])));
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf((int) value);
            }
        });

        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);
        pieChart.setCenterText("Mood\nDistribution");
        pieChart.setCenterTextSize(14f);
        pieChart.setCenterTextColor(Color.parseColor("#9333EA"));
        pieChart.invalidate();
    }

    private float getMoodValue(String mood) {
        if (mood.contains("happy")) return 95f;
        if (mood.contains("excited")) return 90f;
        if (mood.contains("confident")) return 85f;
        if (mood.contains("grateful")) return 88f;
        if (mood.contains("content")) return 80f;
        if (mood.contains("calm")) return 75f;
        if (mood.contains("tired")) return 45f;
        if (mood.contains("anxious")) return 35f;
        if (mood.contains("stressed")) return 25f;
        if (mood.contains("sad")) return 30f;
        if (mood.contains("lonely")) return 35f;
        if (mood.contains("angry")) return 20f;
        return 50f;
    }

    private List<Integer> getMoodColors(List<String> labels) {
        List<Integer> colors = new ArrayList<>();
        for (String label : labels) {
            String mood = label.toLowerCase();
            if (mood.contains("happy")) colors.add(Color.parseColor("#4CAF50"));
            else if (mood.contains("excited")) colors.add(Color.parseColor("#FF9800"));
            else if (mood.contains("confident")) colors.add(Color.parseColor("#2196F3"));
            else if (mood.contains("grateful")) colors.add(Color.parseColor("#9C27B0"));
            else if (mood.contains("content")) colors.add(Color.parseColor("#00BCD4"));
            else if (mood.contains("calm")) colors.add(Color.parseColor("#009688"));
            else if (mood.contains("tired")) colors.add(Color.parseColor("#795548"));
            else if (mood.contains("anxious")) colors.add(Color.parseColor("#FFC107"));
            else if (mood.contains("stressed")) colors.add(Color.parseColor("#F44336"));
            else if (mood.contains("sad")) colors.add(Color.parseColor("#2196F3"));
            else if (mood.contains("lonely")) colors.add(Color.parseColor("#607D8B"));
            else if (mood.contains("angry")) colors.add(Color.parseColor("#E91E63"));
            else colors.add(Color.parseColor("#9E9E9E"));
        }
        return colors;
    }

    private List<Integer> getMoodColorsForPie(String[] moods) {
        List<Integer> colors = new ArrayList<>();
        for (String mood : moods) {
            if (mood.contains("happy")) colors.add(Color.parseColor("#4CAF50"));
            else if (mood.contains("excited")) colors.add(Color.parseColor("#FF9800"));
            else if (mood.contains("confident")) colors.add(Color.parseColor("#2196F3"));
            else if (mood.contains("grateful")) colors.add(Color.parseColor("#9C27B0"));
            else if (mood.contains("content")) colors.add(Color.parseColor("#00BCD4"));
            else if (mood.contains("calm")) colors.add(Color.parseColor("#009688"));
            else if (mood.contains("tired")) colors.add(Color.parseColor("#795548"));
            else if (mood.contains("anxious")) colors.add(Color.parseColor("#FFC107"));
            else if (mood.contains("stressed")) colors.add(Color.parseColor("#F44336"));
            else if (mood.contains("sad")) colors.add(Color.parseColor("#2196F3"));
            else if (mood.contains("lonely")) colors.add(Color.parseColor("#607D8B"));
            else if (mood.contains("angry")) colors.add(Color.parseColor("#E91E63"));
            else colors.add(Color.parseColor("#9E9E9E"));
        }
        return colors;
    }

    private void updateSummary(List<MoodEntry> moods, String period) {
        if (moods.isEmpty()) {
            summaryText.setText("No mood data available for this period.");
            return;
        }

        Map<String, Integer> moodCounts = new HashMap<>();
        float totalValue = 0;
        for (MoodEntry entry : moods) {
            String mood = entry.mood.toLowerCase();
            moodCounts.put(mood, moodCounts.getOrDefault(mood, 0) + 1);
            totalValue += getMoodValue(mood);
        }

        float avgMood = totalValue / moods.size();
        String mostCommon = "";
        int maxCount = 0;
        for (Map.Entry<String, Integer> entry : moodCounts.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostCommon = entry.getKey();
            }
        }

        String summary = String.format(Locale.getDefault(),
                "Total Entries: %d\nAverage Mood Score: %.1f/100\nMost Common: %s (%d times)",
                moods.size(), avgMood, capitalizeFirst(mostCommon), maxCount);

        summaryText.setText(summary);
    }

    private void showEmptyState() {
        barChart.setData(null);
        lineChart.setData(null);
        pieChart.setData(null);
        barChart.invalidate();
        lineChart.invalidate();
        pieChart.invalidate();
        summaryText.setText("No mood data available for this period. Start logging your moods!");
    }

    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}

