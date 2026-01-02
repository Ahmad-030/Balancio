package com.balancio.lifestyle;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.balancio.lifestyle.database.DatabaseHelper;
import com.balancio.lifestyle.models.HistoryEntry;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvHabitsCount, tvTasksCount, tvFitnessCount, tvMoodStatus;
    private CardView cardLifestyle, cardHistory, cardAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupClickListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateTodaySummary();
    }

    private void initViews() {
        tvHabitsCount = findViewById(R.id.tvHabitsCount);
        tvTasksCount = findViewById(R.id.tvTasksCount);
        tvFitnessCount = findViewById(R.id.tvFitnessCount);
        tvMoodStatus = findViewById(R.id.tvMoodStatus);

        cardLifestyle = findViewById(R.id.cardLifestyle);
        cardHistory = findViewById(R.id.cardHistory);
        cardAbout = findViewById(R.id.cardAbout);
    }

    private void setupClickListeners() {
        cardLifestyle.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, LifestyleManagerActivity.class));
        });

        cardHistory.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SearchHistoryActivity.class));
        });

        cardAbout.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AboutActivity.class));
        });
    }

    private void updateTodaySummary() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        List<HistoryEntry> todayEntries = dbHelper.getEntriesByDate(today);

        int habits = 0, tasks = 0, fitness = 0;
        String mood = "Not tracked";

        for (HistoryEntry entry : todayEntries) {
            switch (entry.getType()) {
                case "Habit":
                    habits++;
                    break;
                case "Task":
                    tasks++;
                    break;
                case "Fitness":
                    fitness++;
                    break;
                case "Mood":
                    mood = entry.getDescription();
                    break;
            }
        }

        tvHabitsCount.setText(String.valueOf(habits));
        tvTasksCount.setText(String.valueOf(tasks));
        tvFitnessCount.setText(String.valueOf(fitness));
        tvMoodStatus.setText(mood);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}