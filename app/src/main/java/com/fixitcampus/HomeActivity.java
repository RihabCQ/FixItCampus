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
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Screen 1 - Home: displays campus reports with search, status filters, FAB (+), and bottom navigation.
 */
public class HomeActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ReportAdapter adapter;
    private RecyclerView rvReports;
    private TextView tvEmpty;
    private EditText etSearch;
    private LinearLayout layoutFilters;

    private String currentStatusFilter = "TOUS";
    private final String[] statuses = {"TOUS", "NOUVEAU", "AFFECTÉ", "EN_COURS", "RÉSOLU", "CLÔTURÉ"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            sessionManager.logout(this);
            return;
        }

        TextView tvWelcome = findViewById(R.id.tvWelcomeUser);
        tvWelcome.setText("Bonjour, " + sessionManager.getFullName());

        etSearch = findViewById(R.id.etSearchHome);
        layoutFilters = findViewById(R.id.layoutStatusFilters);
        rvReports = findViewById(R.id.rvHomeReports);
        tvEmpty = findViewById(R.id.tvEmptyHome);

        rvReports.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReportAdapter(this, dbHelper.getAllReports(), report -> {
            Intent intent = new Intent(HomeActivity.this, ReportDetailActivity.class);
            intent.putExtra("reportId", report.getId());
            startActivity(intent);
        });
        rvReports.setAdapter(adapter);

        setupFilterChips();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadReports();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        FloatingActionButton fab = findViewById(R.id.fabNewReport);
        fab.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, NewReportActivity.class)));

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReports();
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
                loadReports();
            });

            layoutFilters.addView(chip);
        }
    }

    private void loadReports() {
        String query = etSearch.getText().toString();
        List<Report> list = dbHelper.searchAndFilterReports(query, currentStatusFilter, 0, 0);
        adapter.updateList(list);
        if (list.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvReports.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvReports.setVisibility(View.VISIBLE);
        }
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavUser);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_my_reports) {
                startActivity(new Intent(this, MyReportsActivity.class));
                finish();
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
}
