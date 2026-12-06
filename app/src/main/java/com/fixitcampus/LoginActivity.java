package com.fixitcampus;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Handles user login via SQLite and redirects according to role (USER, TECHNICIAN, ADMIN).
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoRegister = findViewById(R.id.tvGoRegister);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvGoRegister.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        // Demo quick-fill buttons
        findViewById(R.id.btnDemoUser).setOnClickListener(v -> {
            etEmail.setText("student@fixitcampus.com");
            etPassword.setText("123456");
        });
        findViewById(R.id.btnDemoTech).setOnClickListener(v -> {
            etEmail.setText("technician@fixitcampus.com");
            etPassword.setText("123456");
        });
        findViewById(R.id.btnDemoAdmin).setOnClickListener(v -> {
            etEmail.setText("admin@fixitcampus.com");
            etPassword.setText("123456");
        });
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = dbHelper.checkLogin(email, password);
        if (user == null) {
            Toast.makeText(this, "Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!user.isActive()) {
            Toast.makeText(this, "Ce compte a été désactivé par l'administrateur", Toast.LENGTH_LONG).show();
            return;
        }

        sessionManager.createSession(user);

        Intent intent;
        if ("ADMIN".equals(user.getRole())) {
            intent = new Intent(this, AdminDashboardActivity.class);
        } else if ("TECHNICIAN".equals(user.getRole())) {
            intent = new Intent(this, TechnicianTasksActivity.class);
        } else {
            intent = new Intent(this, HomeActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
