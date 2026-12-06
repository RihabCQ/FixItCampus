package com.fixitcampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

/**
 * Displays tasks assigned to the logged-in Technician.
 */
public class TechnicianTasksActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ReportAdapter adapter;
    private RecyclerView rvTasks;
    private TextView tvEmpty;
    private LinearLayout layoutFilters;

    private String currentStatusFilter = "TOUS";
    private final String[] statuses = {"TOUS", "AFFECTÉ", "EN_COURS", "RÉSOLU", "CLÔTURÉ", "ROUVERT"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician_tasks);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        // Permission check in Java code
        if (!sessionManager.isLoggedIn() || !"TECHNICIAN".equals(sessionManager.getRole())) {
            Toast.makeText(this, "Accès réservé aux techniciens", Toast.LENGTH_SHORT).show();
            sessionManager.logout(this);
            return;
        }

        TextView tvWelcome = findViewById(R.id.tvTechWelcome);
        tvWelcome.setText("Technicien : " + sessionManager.getFullName());

        layoutFilters = findViewById(R.id.layoutTechFilters);
        rvTasks = findViewById(R.id.rvTechTasks);
        tvEmpty = findViewById(R.id.tvEmptyTechTasks);

        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReportAdapter(this, dbHelper.getReportsByTechnician(sessionManager.getUserId()), report -> {
            Intent intent = new Intent(this, InterventionActivity.class);
            intent.putExtra("reportId", report.getId());
            startActivity(intent);
        });
        rvTasks.setAdapter(adapter);

        setupFilters();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavTech);
        bottomNav.setSelectedItemId(R.id.nav_tasks);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_tasks) {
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
        loadTasks();
    }

    private void setupFilters() {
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
                setupFilters();
                loadTasks();
            });
            layoutFilters.addView(chip);
        }
    }

    private void loadTasks() {
        List<Report> list = dbHelper.searchAndFilterReports("", currentStatusFilter, 0, sessionManager.getUserId());
        adapter.updateList(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        rvTasks.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
    }
}
