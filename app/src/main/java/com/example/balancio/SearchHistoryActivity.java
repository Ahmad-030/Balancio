package com.balancio.lifestyle;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.balancio.lifestyle.adapters.HistoryAdapter;
import com.balancio.lifestyle.database.DatabaseHelper;
import com.balancio.lifestyle.models.HistoryEntry;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SearchHistoryActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private List<HistoryEntry> historyList;
    private List<HistoryEntry> filteredList;
    private EditText etSearch;
    private TextView tvNoHistory;
    private Button btnClearAll;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_history);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupRecyclerView();
        setupSearch();
        setupClickListeners();
        loadHistory();
    }

    private void initViews() {
        etSearch = findViewById(R.id.etSearch);
        recyclerView = findViewById(R.id.recyclerHistory);
        tvNoHistory = findViewById(R.id.tvNoHistory);
        btnClearAll = findViewById(R.id.btnClearAll);
        fabAdd = findViewById(R.id.fabAdd);
    }

    private void setupRecyclerView() {
        historyList = new ArrayList<>();
        filteredList = new ArrayList<>();
        adapter = new HistoryAdapter(this, filteredList, this::onDeleteEntry);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterHistory(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupClickListeners() {
        btnClearAll.setOnClickListener(v -> showClearAllDialog());
        fabAdd.setOnClickListener(v -> showAddManualEntryDialog());
    }

    private void loadHistory() {
        historyList = dbHelper.getAllHistoryEntries();
        filteredList.clear();
        filteredList.addAll(historyList);
        adapter.notifyDataSetChanged();
        updateEmptyView();
    }

    private void filterHistory(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(historyList);
        } else {
            String lowerQuery = query.toLowerCase();
            for (HistoryEntry entry : historyList) {
                if (entry.getType().toLowerCase().contains(lowerQuery) ||
                        entry.getDescription().toLowerCase().contains(lowerQuery) ||
                        entry.getTimestamp().toLowerCase().contains(lowerQuery)) {
                    filteredList.add(entry);
                }
            }
        }
        adapter.notifyDataSetChanged();
        updateEmptyView();
    }

    private void onDeleteEntry(int position) {
        HistoryEntry entry = filteredList.get(position);
        dbHelper.deleteHistoryEntry(entry.getId());
        historyList.remove(entry);
        filteredList.remove(position);
        adapter.notifyItemRemoved(position);
        Toast.makeText(this, "Entry deleted", Toast.LENGTH_SHORT).show();
        updateEmptyView();
    }

    private void showClearAllDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear All History")
                .setMessage(getString(R.string.confirm_clear))
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    dbHelper.clearAllHistory();
                    historyList.clear();
                    filteredList.clear();
                    adapter.notifyDataSetChanged();
                    updateEmptyView();
                    Toast.makeText(this, "All history cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void showAddManualEntryDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_manual_entry);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        EditText etDescription = dialog.findViewById(R.id.etManualDescription);
        Button btnSave = dialog.findViewById(R.id.btnSaveManual);
        Button btnCancel = dialog.findViewById(R.id.btnCancelManual);

        btnSave.setOnClickListener(v -> {
            String description = etDescription.getText().toString().trim();
            if (!description.isEmpty()) {
                String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                        Locale.getDefault()).format(new Date());
                dbHelper.addHistoryEntry("Manual", description, timestamp);
                loadHistory();
                dialog.dismiss();
                Toast.makeText(this, "Manual entry added", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Please enter a description", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void updateEmptyView() {
        if (filteredList.isEmpty()) {
            tvNoHistory.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvNoHistory.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}