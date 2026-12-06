package com.fixitcampus;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.util.List;

/**
 * Screen 2 - New Report: allows a user to submit a campus incident with category cards, location, and photo.
 */
public class NewReportActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private EditText etTitle, etDescription;
    private GridLayout gridCategories;
    private Spinner spinnerBuilding, spinnerRoom, spinnerPriority;
    private ImageView ivPreview;

    private String selectedCategory = "";
    private String savedPhotoPath = "";
    private Uri cameraImageUri;

    // Modern Android Photo Picker
    private final ActivityResultLauncher<PickVisualMediaRequest> pickMediaLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    savedPhotoPath = UiHelper.saveCompressedImage(this, uri);
                    if (!savedPhotoPath.isEmpty()) {
                        ivPreview.setVisibility(View.VISIBLE);
                        UiHelper.loadReportImage(ivPreview, savedPhotoPath);
                    }
                }
            });

    // Camera capture launcher
    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && cameraImageUri != null) {
                    savedPhotoPath = UiHelper.saveCompressedImage(this, cameraImageUri);
                    if (!savedPhotoPath.isEmpty()) {
                        ivPreview.setVisibility(View.VISIBLE);
                        UiHelper.loadReportImage(ivPreview, savedPhotoPath);
                    }
                }
            });

    private final ActivityResultLauncher<String> cameraPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    launchCamera();
                } else {
                    Toast.makeText(this, "Permission caméra refusée", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_report);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        findViewById(R.id.btnBackNewReport).setOnClickListener(v -> finish());

        etTitle = findViewById(R.id.etReportTitle);
        etDescription = findViewById(R.id.etReportDescription);
        gridCategories = findViewById(R.id.gridCategories);
        spinnerBuilding = findViewById(R.id.spinnerBuilding);
        spinnerRoom = findViewById(R.id.spinnerRoom);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        ivPreview = findViewById(R.id.ivNewReportPreview);

        setupCategoryCards();
        setupSpinners();

        findViewById(R.id.btnPickGallery).setOnClickListener(v ->
                pickMediaLauncher.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build())
        );

        findViewById(R.id.btnTakePhoto).setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                cameraPermLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        Button btnSubmit = findViewById(R.id.btnSubmitReport);
        btnSubmit.setOnClickListener(v -> submitReport());
    }

    private void launchCamera() {
        try {
            File dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            File photoFile = new File(dir, "cam_" + System.currentTimeMillis() + ".jpg");
            cameraImageUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
            takePictureLauncher.launch(cameraImageUri);
        } catch (Exception e) {
            Toast.makeText(this, "Impossible d'ouvrir la caméra", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupCategoryCards() {
        gridCategories.removeAllViews();
        List<Category> categories = dbHelper.getAllCategories();
        if (!categories.isEmpty() && selectedCategory.isEmpty()) {
            selectedCategory = categories.get(0).getName();
        }

        for (Category cat : categories) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(28, 24, 28, 24);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(8, 8, 8, 8);
            card.setLayoutParams(params);

            ImageView icon = new ImageView(this);
            icon.setImageResource(R.drawable.ic_category);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(44, 44);
            iconParams.setMarginEnd(16);
            icon.setLayoutParams(iconParams);

            TextView tvName = new TextView(this);
            tvName.setText(cat.getName());
            tvName.setTextSize(13);
            tvName.setTextColor(ContextCompat.getColor(this, R.color.text_main));

            card.addView(icon);
            card.addView(tvName);

            if (cat.getName().equals(selectedCategory)) {
                card.setBackgroundResource(R.drawable.bg_category_card_selected);
            } else {
                card.setBackgroundResource(R.drawable.bg_card_rounded);
            }

            card.setOnClickListener(v -> {
                selectedCategory = cat.getName();
                setupCategoryCards();
            });

            gridCategories.addView(card);
        }
    }

    private void setupSpinners() {
        List<String> buildings = dbHelper.getAllBuildingNames();
        ArrayAdapter<String> buildingAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, buildings);
        spinnerBuilding.setAdapter(buildingAdapter);

        spinnerBuilding.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedBuilding = buildings.get(position);
                List<String> rooms = dbHelper.getRoomsByBuildingName(selectedBuilding);
                if (rooms.isEmpty()) {
                    rooms.add("Autre / Couloir");
                }
                ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(NewReportActivity.this, android.R.layout.simple_spinner_dropdown_item, rooms);
                spinnerRoom.setAdapter(roomAdapter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        String[] priorities = {"MOYENNE", "FAIBLE", "HAUTE", "URGENTE"};
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorities);
        spinnerPriority.setAdapter(priorityAdapter);
    }

    private void submitReport() {
        String title = etTitle.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Veuillez saisir un titre", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(selectedCategory)) {
            Toast.makeText(this, "Veuillez choisir une catégorie", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(desc)) {
            Toast.makeText(this, "Veuillez saisir une description", Toast.LENGTH_SHORT).show();
            return;
        }

        String building = spinnerBuilding.getSelectedItem() != null ? spinnerBuilding.getSelectedItem().toString() : "";
        String room = spinnerRoom.getSelectedItem() != null ? spinnerRoom.getSelectedItem().toString() : "";
        String priority = spinnerPriority.getSelectedItem() != null ? spinnerPriority.getSelectedItem().toString() : "MOYENNE";

        Report report = new Report();
        report.setTitle(title);
        report.setDescription(desc);
        report.setCategory(selectedCategory);
        report.setBuilding(building);
        report.setRoom(room);
        report.setPriority(priority);
        report.setPhotoPath(savedPhotoPath);
        report.setReporterId(sessionManager.getUserId());

        long id = dbHelper.insertReport(report);
        if (id > 0) {
            Toast.makeText(this, "Signalement envoyé avec succès !", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de l'envoi", Toast.LENGTH_SHORT).show();
        }
    }
}
