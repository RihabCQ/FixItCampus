package com.fixitcampus;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

/**
 * Displays personal reports created by the currently logged-in user.
 */
public class MyReportsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ReportAdapter adapter;
    private RecyclerView rvReports;
    private TextView tvEmpty;
    private EditText etSearch;
    private LinearLayout layoutFilters;

    private String currentStatusFilter = "TOUS";
    private final String[] statuses = {"TOUS", "NOUVEAU", "AFFECTÉ", "EN_COURS", "RÉSOLU", "CLÔTURÉ", "REJETÉ", "ROUVERT"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reports);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        etSearch = findViewById(R.id.etSearchMyReports);
        layoutFilters = findViewById(R.id.layoutMyReportFilters);
        rvReports = findViewById(R.id.rvMyReports);
        tvEmpty = findViewById(R.id.tvEmptyMyReports);

        rvReports.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReportAdapter(this, dbHelper.getReportsByUser(sessionManager.getUserId()), report -> {
            Intent intent = new Intent(this, ReportDetailActivity.class);
            intent.putExtra("reportId", report.getId());
            startActivity(intent);
        });
        rvReports.setAdapter(adapter);

        setupFilterChips();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { loadMyReports(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.fabMyReportsNew).setOnClickListener(v ->
                startActivity(new Intent(this, NewReportActivity.class)));

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavUser);
        bottomNav.setSelectedItemId(R.id.nav_my_reports);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_my_reports) {
                return true;
            } else if (id == R.id.nav_notifications) {
                startActivity(new Intent(this, NotificationsActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyReports();
    }

    private void setupFilterChips() {
        layoutFilters.removeAllViews();
        for (String status : statuses) {
            TextView chip = new TextView(this);
            chip.setText(status);
            chip.setTextSize(12);
            chip.setPadding(32, 16, 32, 16);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMarginEnd(16);
            chip.setLayoutParams(params);

            if (status.equals(currentStatusFilter)) {
                chip.setBackgroundResource(R.drawable.bg_chip_selected);
                chip.setTextColor(ContextCompat.getColor(this, R.color.white));
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_unselected);
                chip.setTextColor(ContextCompat.getColor(this, R.color.text_main));
            }

            chip.setOnClickListener(v -> {
                currentStatusFilter = status;
                setupFilterChips();
                loadMyReports();
            });
            layoutFilters.addView(chip);
        }
    }

    private void loadMyReports() {
        String q = etSearch.getText().toString();
        List<Report> list = dbHelper.searchAndFilterReports(q, currentStatusFilter, sessionManager.getUserId(), 0);
        adapter.updateList(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        rvReports.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
    }
}
