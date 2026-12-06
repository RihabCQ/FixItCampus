package com.fixitcampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

/**
 * Screen 4 - Notifications: displays read/unread notifications for the logged-in user.
 */
public class NotificationsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private NotificationAdapter adapter;
    private RecyclerView rvNotifications;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        rvNotifications = findViewById(R.id.rvNotifications);
        tvEmpty = findViewById(R.id.tvEmptyNotifications);

        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter(this, dbHelper.getNotifications(sessionManager.getUserId()), item -> {
            dbHelper.updateNotificationRead(item.getId());
            loadNotifications();
        });
        rvNotifications.setAdapter(adapter);

        findViewById(R.id.tvMarkAllRead).setOnClickListener(v -> {
            dbHelper.markAllNotificationsRead(sessionManager.getUserId());
            loadNotifications();
        });

        setupBottomNav();
        loadNotifications();
    }

    private void loadNotifications() {
        List<NotificationItem> list = dbHelper.getNotifications(sessionManager.getUserId());
        adapter.updateList(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        rvNotifications.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavNotifications);
        String role = sessionManager.getRole();

        if ("TECHNICIAN".equals(role)) {
            bottomNav.getMenu().clear();
            bottomNav.inflateMenu(R.menu.menu_technician_bottom);
            bottomNav.setSelectedItemId(R.id.nav_notifications);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_tasks) {
                    startActivity(new Intent(this, TechnicianTasksActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_notifications) {
                    return true;
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    finish();
                    return true;
                }
                return false;
            });
        } else {
            bottomNav.setSelectedItemId(R.id.nav_notifications);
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
}
