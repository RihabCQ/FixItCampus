package com.fixitcampus;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Displays and allows editing the current user's profile, and provides logout.
 */
public class ProfileActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private TextView tvNameHeader, tvRoleBadge, tvEmail;
    private EditText etFullName, etPhone, etSpeciality;
    private LinearLayout layoutSpeciality;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        tvNameHeader = findViewById(R.id.tvProfileNameHeader);
        tvRoleBadge = findViewById(R.id.tvProfileRoleBadge);
        tvEmail = findViewById(R.id.tvProfileEmail);
        etFullName = findViewById(R.id.etProfileFullName);
        etPhone = findViewById(R.id.etProfilePhone);
        etSpeciality = findViewById(R.id.etProfileSpeciality);
        layoutSpeciality = findViewById(R.id.layoutSpeciality);

        loadUserData();

        findViewById(R.id.btnSaveProfile).setOnClickListener(v -> saveProfile());
        findViewById(R.id.btnLogout).setOnClickListener(v -> sessionManager.logout(this));

        setupBottomNav();
    }

    private void loadUserData() {
        User user = dbHelper.getUserById(sessionManager.getUserId());
        if (user == null) {
            sessionManager.logout(this);
            return;
        }
        tvNameHeader.setText(user.getFullName());
        tvRoleBadge.setText(user.getRole());
        tvEmail.setText(user.getEmail());
        etFullName.setText(user.getFullName());
        etPhone.setText(user.getPhone());

        if ("TECHNICIAN".equals(user.getRole())) {
            layoutSpeciality.setVisibility(View.VISIBLE);
            etSpeciality.setText(user.getSpeciality());
        } else {
            layoutSpeciality.setVisibility(View.GONE);
        }
    }

    private void saveProfile() {
        String name = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String spec = etSpeciality.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Le nom complet est obligatoire", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.updateUserProfile(sessionManager.getUserId(), name, phone, spec)) {
            User updated = dbHelper.getUserById(sessionManager.getUserId());
            if (updated != null) {
                sessionManager.createSession(updated);
            }
            tvNameHeader.setText(name);
            Toast.makeText(this, "Profil mis à jour", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Erreur lors de la mise à jour", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavProfile);
        String role = sessionManager.getRole();

        if ("ADMIN".equals(role)) {
            bottomNav.getMenu().clear();
            bottomNav.inflateMenu(R.menu.menu_admin_bottom);
            bottomNav.setSelectedItemId(R.id.nav_profile);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_dashboard) {
                    startActivity(new Intent(this, AdminDashboardActivity.class));
                    finish();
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
                    return true;
                }
                return false;
            });
        } else if ("TECHNICIAN".equals(role)) {
            bottomNav.getMenu().clear();
            bottomNav.inflateMenu(R.menu.menu_technician_bottom);
            bottomNav.setSelectedItemId(R.id.nav_profile);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_tasks) {
                    startActivity(new Intent(this, TechnicianTasksActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_notifications) {
                    startActivity(new Intent(this, NotificationsActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_profile) {
                    return true;
                }
                return false;
            });
        } else {
            bottomNav.setSelectedItemId(R.id.nav_profile);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    startActivity(new Intent(this, HomeActivity.class));
                    finish();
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
                    return true;
                }
                return false;
            });
        }
    }
}
