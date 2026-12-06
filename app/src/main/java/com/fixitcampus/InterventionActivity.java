package com.fixitcampus;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
 * Allows a Technician to start an intervention (EN_COURS), mark it RÉSOLU,
 * add an intervention description, and attach an after-intervention photo.
 */
public class InterventionActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int reportId;

    private ImageView ivPhoto, ivAfterPreview;
    private TextView tvStatus, tvPriority, tvTitle, tvLocation, tvDescription;
    private EditText etNote;
    private LinearLayout layoutHistory;
    private Button btnStart, btnResolve;

    private String afterPhotoPath = "";
    private Uri cameraUri;

    private final ActivityResultLauncher<PickVisualMediaRequest> pickMedia =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    afterPhotoPath = UiHelper.saveCompressedImage(this, uri);
                    if (!afterPhotoPath.isEmpty()) {
                        ivAfterPreview.setVisibility(View.VISIBLE);
                        UiHelper.loadReportImage(ivAfterPreview, afterPhotoPath);
                    }
                }
            });

    private final ActivityResultLauncher<Uri> takePicture =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && cameraUri != null) {
                    afterPhotoPath = UiHelper.saveCompressedImage(this, cameraUri);
                    if (!afterPhotoPath.isEmpty()) {
                        ivAfterPreview.setVisibility(View.VISIBLE);
                        UiHelper.loadReportImage(ivAfterPreview, afterPhotoPath);
                    }
                }
            });

    private final ActivityResultLauncher<String> cameraPerm =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) launchCamera();
                else Toast.makeText(this, "Permission caméra refusée", Toast.LENGTH_SHORT).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intervention);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn() || !"TECHNICIAN".equals(sessionManager.getRole())) {
            Toast.makeText(this, "Accès réservé aux techniciens", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        reportId = getIntent().getIntExtra("reportId", -1);
        if (reportId == -1) {
            finish();
            return;
        }

        findViewById(R.id.btnBackIntervention).setOnClickListener(v -> finish());

        ivPhoto = findViewById(R.id.ivIntervPhoto);
        ivAfterPreview = findViewById(R.id.ivAfterPreview);
        tvStatus = findViewById(R.id.tvIntervStatus);
        tvPriority = findViewById(R.id.tvIntervPriority);
        tvTitle = findViewById(R.id.tvIntervTitle);
        tvLocation = findViewById(R.id.tvIntervLocation);
        tvDescription = findViewById(R.id.tvIntervDescription);
        etNote = findViewById(R.id.etInterventionNote);
        layoutHistory = findViewById(R.id.layoutIntervHistory);
        btnStart = findViewById(R.id.btnStartIntervention);
        btnResolve = findViewById(R.id.btnMarkResolved);

        findViewById(R.id.btnAfterGallery).setOnClickListener(v ->
                pickMedia.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build())
        );

        findViewById(R.id.btnAfterCamera).setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                cameraPerm.launch(Manifest.permission.CAMERA);
            }
        });

        btnStart.setOnClickListener(v -> {
            String note = etNote.getText().toString().trim();
            if (TextUtils.isEmpty(note)) note = "Intervention démarrée";
            dbHelper.updateReportStatus(reportId, "EN_COURS", sessionManager.getFullName(), note, afterPhotoPath);
            Toast.makeText(this, "Statut changé à EN_COURS", Toast.LENGTH_SHORT).show();
            loadTask();
        });

        btnResolve.setOnClickListener(v -> {
            String note = etNote.getText().toString().trim();
            if (TextUtils.isEmpty(note)) {
                Toast.makeText(this, "Veuillez décrire l'intervention effectuée", Toast.LENGTH_SHORT).show();
                return;
            }
            dbHelper.updateReportStatus(reportId, "RÉSOLU", sessionManager.getFullName(), note, afterPhotoPath);
            dbHelper.insertComment(reportId, sessionManager.getUserId(), "Intervention terminée : " + note);
            Toast.makeText(this, "Intervention marquée RÉSOLU !", Toast.LENGTH_SHORT).show();
            loadTask();
        });

        loadTask();
    }

    private void launchCamera() {
        try {
            File dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            File photoFile = new File(dir, "after_" + System.currentTimeMillis() + ".jpg");
            cameraUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
            takePicture.launch(cameraUri);
        } catch (Exception e) {
            Toast.makeText(this, "Impossible d'ouvrir la caméra", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadTask() {
        Report r = dbHelper.getReportById(reportId);
        if (r == null) {
            finish();
            return;
        }

        UiHelper.loadReportImage(ivPhoto, r.getPhotoPath());
        UiHelper.styleStatusBadge(this, tvStatus, r.getStatus());
        UiHelper.stylePriorityIndicator(this, tvPriority, r.getPriority());

        tvTitle.setText(r.getTitle());
        tvLocation.setText(r.getCategory() + " • " + r.getBuilding() + " • " + r.getRoom());
        tvDescription.setText(r.getDescription());

        if (r.getAfterPhotoPath() != null && !r.getAfterPhotoPath().isEmpty()) {
            afterPhotoPath = r.getAfterPhotoPath();
            ivAfterPreview.setVisibility(View.VISIBLE);
            UiHelper.loadReportImage(ivAfterPreview, afterPhotoPath);
        }

        layoutHistory.removeAllViews();
        List<StatusHistory> history = dbHelper.getStatusHistory(reportId);
        for (StatusHistory sh : history) {
            TextView tv = new TextView(this);
            String line = "• " + sh.getNewStatus() + " (" + sh.getChangedAt() + ") - " + sh.getChangedBy();
            if (sh.getNote() != null && !sh.getNote().isEmpty()) {
                line += "\n   " + sh.getNote();
            }
            tv.setText(line);
            tv.setTextSize(12);
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_main));
            tv.setPadding(0, 6, 0, 6);
            layoutHistory.addView(tv);
        }
    }
}
