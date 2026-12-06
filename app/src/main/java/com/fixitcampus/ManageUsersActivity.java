package com.fixitcampus;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Allows Administrators to change user roles and activate/deactivate user accounts.
 */
public class ManageUsersActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn() || !"ADMIN".equals(sessionManager.getRole())) {
            Toast.makeText(this, "Accès réservé aux administrateurs", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        RecyclerView rvUsers = findViewById(R.id.rvAdminUsers);
        rvUsers.setLayoutManager(new LinearLayoutManager(this));

        adapter = new UserAdapter(this, dbHelper.getAllUsers(), new UserAdapter.OnUserActionListener() {
            @Override
            public void onChangeRole(User user) {
                showRoleDialog(user);
            }

            @Override
            public void onToggleActive(User user) {
                if (user.getId() == sessionManager.getUserId()) {
                    Toast.makeText(ManageUsersActivity.this, "Vous ne pouvez pas désactiver votre propre compte", Toast.LENGTH_SHORT).show();
                    return;
                }
                int newActive = user.isActive() ? 0 : 1;
                dbHelper.updateUserActive(user.getId(), newActive);
                adapter.updateList(dbHelper.getAllUsers());
            }
        });
        rvUsers.setAdapter(adapter);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavAdmin);
        bottomNav.setSelectedItemId(R.id.nav_users);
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
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void showRoleDialog(User user) {
        String[] roles = {"USER", "TECHNICIAN", "ADMIN"};
        new AlertDialog.Builder(this)
                .setTitle("Changer le rôle de " + user.getFullName())
                .setItems(roles, (dialog, which) -> {
                    dbHelper.updateUserRole(user.getId(), roles[which]);
                    adapter.updateList(dbHelper.getAllUsers());
                    Toast.makeText(this, "Rôle mis à jour : " + roles[which], Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
