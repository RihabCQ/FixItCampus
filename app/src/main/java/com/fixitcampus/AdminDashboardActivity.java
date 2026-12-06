package com.fixitcampus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Admin Dashboard displaying campus incident statistics and quick management links.
 */
public class AdminDashboardActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private TextView tvTotal, tvUrgent, tvNew, tvResolved;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn() || !"ADMIN".equals(sessionManager.getRole())) {
            Toast.makeText(this, "Accès réservé aux administrateurs", Toast.LENGTH_SHORT).show();
            sessionManager.logout(this);
            return;
        }

        TextView tvWelcome = findViewById(R.id.tvAdminWelcome);
        tvWelcome.setText("Connecté : " + sessionManager.getFullName());

        tvTotal = findViewById(R.id.tvStatTotal);
        tvUrgent = findViewById(R.id.tvStatUrgent);
        tvNew = findViewById(R.id.tvStatNew);
        tvResolved = findViewById(R.id.tvStatResolved);

        findViewById(R.id.btnAdminManageReports).setOnClickListener(v -> {
            startActivity(new Intent(this, ManageReportsActivity.class));
            finish();
        });
        findViewById(R.id.btnAdminManageUsers).setOnClickListener(v -> {
            startActivity(new Intent(this, ManageUsersActivity.class));
            finish();
        });
        findViewById(R.id.btnAdminManageCategories).setOnClickListener(v ->
                startActivity(new Intent(this, ManageCategoriesActivity.class)));

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavAdmin);
        bottomNav.setSelectedItemId(R.id.nav_dashboard);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                return true;
            } else if (id == R.id.nav_reports) {
                startActivity(new Intent(this, ManageReportsActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_users) {
                startActivity(new Intent(this, ManageUsersActivity.class));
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
        loadStats();
    }

    private void loadStats() {
        tvTotal.setText(String.valueOf(dbHelper.getTotalReportCount()));
        tvUrgent.setText(String.valueOf(dbHelper.getUrgentReportCount()));
        tvNew.setText(String.valueOf(dbHelper.getReportCountByStatus("NOUVEAU")));
        int resolved = dbHelper.getReportCountByStatus("RÉSOLU") + dbHelper.getReportCountByStatus("CLÔTURÉ");
        tvResolved.setText(String.valueOf(resolved));
    }
}
