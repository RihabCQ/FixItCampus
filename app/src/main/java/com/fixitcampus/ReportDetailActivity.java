package com.fixitcampus;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Screen 3 - Report Details: shows full report info, timeline, comments, +1 support, and confirm/reopen actions.
 */
public class ReportDetailActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int reportId;
    private Report currentReport;

    private ImageView ivPhoto, ivAfterPhoto;
    private TextView tvStatus, tvPriority, tvTitle, tvMeta, tvDescription, tvPeople, tvRejectReason;
    private Button btnSupport, btnConfirm, btnReopen;
    private LinearLayout layoutResolutionActions, layoutAfterPhoto, layoutTimeline;
    private RecyclerView rvComments;
    private CommentAdapter commentAdapter;
    private EditText etNewComment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_detail);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        reportId = getIntent().getIntExtra("reportId", -1);

        if (reportId == -1) {
            finish();
            return;
        }

        findViewById(R.id.btnBackDetail).setOnClickListener(v -> finish());

        ivPhoto = findViewById(R.id.ivDetailPhoto);
        ivAfterPhoto = findViewById(R.id.ivDetailAfterPhoto);
        tvStatus = findViewById(R.id.tvDetailStatus);
        tvPriority = findViewById(R.id.tvDetailPriority);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvMeta = findViewById(R.id.tvDetailMeta);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvPeople = findViewById(R.id.tvDetailPeople);
        tvRejectReason = findViewById(R.id.tvDetailRejectReason);
        btnSupport = findViewById(R.id.btnSupportReport);
        btnConfirm = findViewById(R.id.btnConfirmResolution);
        btnReopen = findViewById(R.id.btnReopenReport);
        layoutResolutionActions = findViewById(R.id.layoutResolutionActions);
        layoutAfterPhoto = findViewById(R.id.layoutAfterPhoto);
        layoutTimeline = findViewById(R.id.layoutTimeline);
        rvComments = findViewById(R.id.rvComments);
        etNewComment = findViewById(R.id.etNewComment);

        rvComments.setLayoutManager(new LinearLayoutManager(this));
        commentAdapter = new CommentAdapter(this, dbHelper.getComments(reportId));
        rvComments.setAdapter(commentAdapter);

        btnSupport.setOnClickListener(v -> {
            dbHelper.incrementSupportCount(reportId);
            loadReportDetails();
            Toast.makeText(this, "+1 ajouté !", Toast.LENGTH_SHORT).show();
        });

        btnConfirm.setOnClickListener(v -> {
            dbHelper.updateReportStatus(reportId, "CLÔTURÉ", sessionManager.getFullName(),
                    "Résolution confirmée par l'utilisateur", null);
            loadReportDetails();
            Toast.makeText(this, "Signalement clôturé", Toast.LENGTH_SHORT).show();
        });

        btnReopen.setOnClickListener(v -> {
            dbHelper.updateReportStatus(reportId, "ROUVERT", sessionManager.getFullName(),
                    "Le problème persiste selon l'utilisateur", null);
            loadReportDetails();
            Toast.makeText(this, "Signalement rouvert", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnSendComment).setOnClickListener(v -> {
            String text = etNewComment.getText().toString().trim();
            if (TextUtils.isEmpty(text)) return;
            dbHelper.insertComment(reportId, sessionManager.getUserId(), text);
            etNewComment.setText("");
            commentAdapter.updateList(dbHelper.getComments(reportId));
        });

        loadReportDetails();
    }

    private void loadReportDetails() {
        currentReport = dbHelper.getReportById(reportId);
        if (currentReport == null) {
            finish();
            return;
        }

        UiHelper.loadReportImage(ivPhoto, currentReport.getPhotoPath());
        UiHelper.styleStatusBadge(this, tvStatus, currentReport.getStatus());
        UiHelper.stylePriorityIndicator(this, tvPriority, currentReport.getPriority());

        tvTitle.setText(currentReport.getTitle());
        tvMeta.setText(currentReport.getCategory() + " • " + currentReport.getBuilding() + " • " + currentReport.getRoom());
        tvDescription.setText(currentReport.getDescription());

        String techName = currentReport.getTechnicianName() != null && !currentReport.getTechnicianName().isEmpty()
                ? currentReport.getTechnicianName() : "Non assigné";
        tvPeople.setText("Signalé par : " + currentReport.getReporterName() + " | Technicien : " + techName);

        btnSupport.setText("+1 Soutenir ce signalement (" + currentReport.getSupportCount() + ")");

        if ("REJETÉ".equals(currentReport.getStatus()) && currentReport.getRejectReason() != null && !currentReport.getRejectReason().isEmpty()) {
            tvRejectReason.setVisibility(View.VISIBLE);
            tvRejectReason.setText("Motif du rejet : " + currentReport.getRejectReason());
        } else {
            tvRejectReason.setVisibility(View.GONE);
        }

        if (currentReport.getAfterPhotoPath() != null && !currentReport.getAfterPhotoPath().isEmpty()) {
            layoutAfterPhoto.setVisibility(View.VISIBLE);
            UiHelper.loadReportImage(ivAfterPhoto, currentReport.getAfterPhotoPath());
        } else {
            layoutAfterPhoto.setVisibility(View.GONE);
        }

        // Show Confirm/Reopen buttons only to the reporter when RÉSOLU or CLÔTURÉ
        boolean isReporter = currentReport.getReporterId() == sessionManager.getUserId();
        if (isReporter && ("RÉSOLU".equals(currentReport.getStatus()) || "CLÔTURÉ".equals(currentReport.getStatus()))) {
            layoutResolutionActions.setVisibility(View.VISIBLE);
            btnConfirm.setVisibility("RÉSOLU".equals(currentReport.getStatus()) ? View.VISIBLE : View.GONE);
        } else {
            layoutResolutionActions.setVisibility(View.GONE);
        }

        // Load status timeline
        layoutTimeline.removeAllViews();
        List<StatusHistory> history = dbHelper.getStatusHistory(reportId);
        for (StatusHistory item : history) {
            TextView tv = new TextView(this);
            String line = "• " + item.getNewStatus() + " (" + item.getChangedAt() + ") - " + item.getChangedBy();
            if (item.getNote() != null && !item.getNote().isEmpty()) {
                line += "\n   " + item.getNote();
            }
            tv.setText(line);
            tv.setTextSize(12);
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_main));
            tv.setPadding(0, 6, 0, 6);
            layoutTimeline.addView(tv);
        }

        commentAdapter.updateList(dbHelper.getComments(reportId));
    }
}
