package com.fixitcampus;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

/**
 * Allows Administrators to manage Categories, Buildings, and Rooms in SQLite.
 */
public class ManageCategoriesActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText etNewCategory, etNewBuilding, etNewRoom;
    private Spinner spinnerBuilding;
    private LinearLayout layoutCategoryList, layoutBuildingList, layoutRoomList;
    private List<Category> buildings = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_categories);

        dbHelper = new DatabaseHelper(this);
        SessionManager sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn() || !"ADMIN".equals(sessionManager.getRole())) {
            Toast.makeText(this, "Accès réservé aux administrateurs", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        findViewById(R.id.btnBackManageCats).setOnClickListener(v -> finish());

        etNewCategory = findViewById(R.id.etNewCategory);
        etNewBuilding = findViewById(R.id.etNewBuilding);
        etNewRoom = findViewById(R.id.etNewRoom);
        spinnerBuilding = findViewById(R.id.spinnerAdminBuilding);

        layoutCategoryList = findViewById(R.id.layoutCategoryList);
        layoutBuildingList = findViewById(R.id.layoutBuildingList);
        layoutRoomList = findViewById(R.id.layoutRoomList);

        findViewById(R.id.btnAddCategory).setOnClickListener(v -> {
            String name = etNewCategory.getText().toString().trim();
            if (TextUtils.isEmpty(name)) return;
            dbHelper.insertCategory(name, "ic_category");
            etNewCategory.setText("");
            refreshAll();
        });

        findViewById(R.id.btnAddBuilding).setOnClickListener(v -> {
            String name = etNewBuilding.getText().toString().trim();
            if (TextUtils.isEmpty(name)) return;
            dbHelper.insertBuilding(name);
            etNewBuilding.setText("");
            refreshAll();
        });

        findViewById(R.id.btnAddRoom).setOnClickListener(v -> {
            String name = etNewRoom.getText().toString().trim();
            if (TextUtils.isEmpty(name) || buildings.isEmpty()) return;
            int buildingId = buildings.get(spinnerBuilding.getSelectedItemPosition()).getId();
            dbHelper.insertRoom(buildingId, name);
            etNewRoom.setText("");
            refreshAll();
        });

        refreshAll();
    }

    private void refreshAll() {
        // Categories
        layoutCategoryList.removeAllViews();
        for (Category cat : dbHelper.getAllCategories()) {
            addRow(layoutCategoryList, cat.getName(), () -> {
                dbHelper.deleteCategory(cat.getId());
                refreshAll();
            });
        }

        // Buildings
        buildings = dbHelper.getAllBuildings();
        layoutBuildingList.removeAllViews();
        List<String> buildingNames = new ArrayList<>();
        for (Category b : buildings) {
            buildingNames.add(b.getName());
            addRow(layoutBuildingList, b.getName(), () -> {
                dbHelper.deleteBuilding(b.getId());
                refreshAll();
            });
        }
        spinnerBuilding.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, buildingNames));

        // Rooms
        layoutRoomList.removeAllViews();
        for (Category r : dbHelper.getAllRoomsWithBuilding()) {
            addRow(layoutRoomList, r.getName(), () -> {
                dbHelper.deleteRoom(r.getId());
                refreshAll();
            });
        }
    }

    private void addRow(LinearLayout container, String label, Runnable onDelete) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 10, 0, 10);

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(14);
        tv.setTextColor(ContextCompat.getColor(this, R.color.text_main));
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button btnDel = new Button(this);
        btnDel.setText("Supprimer");
        btnDel.setTextSize(11);
        btnDel.setAllCaps(false);
        btnDel.setTextColor(ContextCompat.getColor(this, R.color.status_rejete));
        btnDel.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        btnDel.setOnClickListener(v -> onDelete.run());

        row.addView(tv);
        row.addView(btnDel);
        container.addView(row);
    }
}
