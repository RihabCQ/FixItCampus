package com.fixitcampus;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Entry point of FixIt Campus. Checks if a user session exists and redirects accordingly.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize SQLite database on first launch so demo accounts are ready
        DatabaseHelper db = new DatabaseHelper(this);
        db.getReadableDatabase();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager session = new SessionManager(MainActivity.this);
            if (!session.isLoggedIn()) {
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            } else {
                String role = session.getRole();
                if ("ADMIN".equals(role)) {
                    startActivity(new Intent(MainActivity.this, AdminDashboardActivity.class));
                } else if ("TECHNICIAN".equals(role)) {
                    startActivity(new Intent(MainActivity.this, TechnicianTasksActivity.class));
                } else {
                    startActivity(new Intent(MainActivity.this, HomeActivity.class));
                }
            }
            finish();
        }, 700);
    }
}
