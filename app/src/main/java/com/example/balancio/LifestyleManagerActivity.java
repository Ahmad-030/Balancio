package com.balancio.lifestyle;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.balancio.lifestyle.adapters.LifestyleAdapter;
import com.balancio.lifestyle.database.DatabaseHelper;
import com.balancio.lifestyle.models.LifestyleItem;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LifestyleManagerActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private LifestyleAdapter adapter;
    private List<LifestyleItem> itemList;
    private CardView cardAddHabit, cardAddTask, cardAddFitness, cardTrackMood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lifestyle_manager);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadItems();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerLifestyle);
        cardAddHabit = findViewById(R.id.cardAddHabit);
        cardAddTask = findViewById(R.id.cardAddTask);
        cardAddFitness = findViewById(R.id.cardAddFitness);
        cardTrackMood = findViewById(R.id.cardTrackMood);
    }

    private void setupRecyclerView() {
        itemList = new ArrayList<>();
        adapter = new LifestyleAdapter(this, itemList, this::onItemComplete, this::onItemDelete);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        cardAddHabit.setOnClickListener(v -> showAddDialog("Habit"));
        cardAddTask.setOnClickListener(v -> showAddDialog("Task"));
        cardAddFitness.setOnClickListener(v -> showAddFitnessDialog());
        cardTrackMood.setOnClickListener(v -> showMoodDialog());
    }

    private void showAddDialog(String type) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_item);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        EditText etName = dialog.findViewById(R.id.etItemName);
        Button btnAdd = dialog.findViewById(R.id.btnAdd);
        Button btnCancel = dialog.findViewById(R.id.btnCancel);

        etName.setHint(type + " Name");

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (!name.isEmpty()) {
                addItem(type, name, "");
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showAddFitnessDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_fitness);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        EditText etActivity = dialog.findViewById(R.id.etFitnessActivity);
        EditText etDuration = dialog.findViewById(R.id.etDuration);
        Button btnAdd = dialog.findViewById(R.id.btnAddFitness);
        Button btnCancel = dialog.findViewById(R.id.btnCancelFitness);

        btnAdd.setOnClickListener(v -> {
            String activity = etActivity.getText().toString().trim();
            String duration = etDuration.getText().toString().trim();

            if (!activity.isEmpty() && !duration.isEmpty()) {
                String details = activity + " - " + duration + " min";
                addItem("Fitness", activity, details);
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showMoodDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_mood);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        RadioGroup radioGroup = dialog.findViewById(R.id.radioGroupMood);
        Button btnSave = dialog.findViewById(R.id.btnSaveMood);
        Button btnCancel = dialog.findViewById(R.id.btnCancelMood);

        btnSave.setOnClickListener(v -> {
            int selectedId = radioGroup.getCheckedRadioButtonId();
            if (selectedId != -1) {
                RadioButton radioButton = dialog.findViewById(selectedId);
                String mood = radioButton.getText().toString();
                saveMoodToHistory(mood);
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Please select a mood", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void addItem(String type, String name, String details) {
        LifestyleItem item = new LifestyleItem(type, name, details);
        itemList.add(0, item);
        adapter.notifyItemInserted(0);
        recyclerView.smoothScrollToPosition(0);
        Toast.makeText(this, type + " added", Toast.LENGTH_SHORT).show();
    }

    private void onItemComplete(int position) {
        LifestyleItem item = itemList.get(position);
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        String description = item.getDetails().isEmpty() ? item.getName() : item.getDetails();

        dbHelper.addHistoryEntry(item.getType(), description, timestamp);
        itemList.remove(position);
        adapter.notifyItemRemoved(position);
        Toast.makeText(this, "Saved to history", Toast.LENGTH_SHORT).show();
    }

    private void onItemDelete(int position) {
        itemList.remove(position);
        adapter.notifyItemRemoved(position);
        Toast.makeText(this, "Item removed", Toast.LENGTH_SHORT).show();
    }

    private void saveMoodToHistory(String mood) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        dbHelper.addHistoryEntry("Mood", mood, timestamp);
        Toast.makeText(this, "Mood tracked: " + mood, Toast.LENGTH_SHORT).show();
    }

    private void loadItems() {
        // Items are temporary and cleared on app restart
        // Only completed items are saved to history
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}