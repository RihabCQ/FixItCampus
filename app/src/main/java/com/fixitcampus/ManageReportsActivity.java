package com.fixitcampus;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

/**
 * Allows Administrators to view all reports, assign them to technicians, change priority, or reject them.
 */
public class ManageReportsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ReportAdapter adapter;
    private LinearLayout layoutFilters;

    private String currentStatusFilter = "TOUS";
    private final String[] statuses = {"TOUS", "NOUVEAU", "AFFECTÉ", "EN_COURS", "RÉSOLU", "CLÔTURÉ", "REJETÉ", "ROUVERT"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_reports);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn() || !"ADMIN".equals(sessionManager.getRole())) {
            Toast.makeText(this, "Accès réservé aux administrateurs", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        layoutFilters = findViewById(R.id.layoutAdminReportFilters);
        RecyclerView rvReports = findViewById(R.id.rvAdminReports);
        rvReports.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ReportAdapter(this, dbHelper.getAllReports(), this::showReportActionDialog);
        rvReports.setAdapter(adapter);

        setupFilters();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavAdmin);
        bottomNav.setSelectedItemId(R.id.nav_reports);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                startActivity(new Intent(this, AdminDashboardActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_reports) {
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
        loadReports();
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
                loadReports();
            });
            layoutFilters.addView(chip);
        }
    }

    private void loadReports() {
        List<Report> list = dbHelper.searchAndFilterReports("", currentStatusFilter, 0, 0);
        adapter.updateList(list);
    }

    private void showReportActionDialog(Report report) {
        String[] actions = {"Voir les détails", "Affecter à un technicien & priorité", "Rejeter le signalement", "Supprimer"};
        new AlertDialog.Builder(this)
                .setTitle(report.getTitle())
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        Intent intent = new Intent(this, ReportDetailActivity.class);
                        intent.putExtra("reportId", report.getId());
                        startActivity(intent);
                    } else if (which == 1) {
                        showAssignDialog(report);
                    } else if (which == 2) {
                        showRejectDialog(report);
                    } else if (which == 3) {
                        dbHelper.deleteReport(report.getId());
                        loadReports();
                        Toast.makeText(this, "Signalement supprimé", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showAssignDialog(Report report) {
        List<User> technicians = dbHelper.getAllTechnicians();
        if (technicians.isEmpty()) {
            Toast.makeText(this, "Aucun technicien actif trouvé", Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        TextView tvTech = new TextView(this);
        tvTech.setText("Technicien :");
        layout.addView(tvTech);

        Spinner spTech = new Spinner(this);
        List<String> techNames = new ArrayList<>();
        for (User t : technicians) {
            techNames.add(t.getFullName());
        }
        spTech.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, techNames));
        layout.addView(spTech);

        TextView tvPrio = new TextView(this);
        tvPrio.setText("Priorité :");
        tvPrio.setPadding(0, 24, 0, 0);
        layout.addView(tvPrio);

        Spinner spPrio = new Spinner(this);
        String[] priorities = {"FAIBLE", "MOYENNE", "HAUTE", "URGENTE"};
        spPrio.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorities));
        for (int i = 0; i < priorities.length; i++) {
            if (priorities[i].equals(report.getPriority())) {
                spPrio.setSelection(i);
                break;
            }
        }
        layout.addView(spPrio);

        new AlertDialog.Builder(this)
                .setTitle("Affecter le signalement")
                .setView(layout)
                .setPositiveButton("Valider & Affecter", (d, w) -> {
                    User selectedTech = technicians.get(spTech.getSelectedItemPosition());
                    String selectedPrio = priorities[spPrio.getSelectedItemPosition()];
                    dbHelper.assignTechnician(report.getId(), selectedTech.getId(), selectedPrio, sessionManager.getFullName());
                    loadReports();
                    Toast.makeText(this, "Signalement affecté à " + selectedTech.getFullName(), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void showRejectDialog(Report report) {
        EditText etReason = new EditText(this);
        etReason.setHint("Motif du rejet...");
        etReason.setPadding(40, 24, 40, 24);

        new AlertDialog.Builder(this)
                .setTitle("Rejeter le signalement")
                .setView(etReason)
                .setPositiveButton("Rejeter", (d, w) -> {
                    String reason = etReason.getText().toString().trim();
                    if (reason.isEmpty()) reason = "Non conforme aux critères";
                    dbHelper.rejectReport(report.getId(), reason, sessionManager.getFullName());
                    loadReports();
                    Toast.makeText(this, "Signalement rejeté", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}
