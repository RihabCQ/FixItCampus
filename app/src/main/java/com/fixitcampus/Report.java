package com.fixitcampus;

/**
 * Simple model representing an incident report on campus.
 */
public class Report {
    private int id;
    private String title;
    private String description;
    private String category;
    private String building;
    private String room;
    private String priority;      // FAIBLE, MOYENNE, HAUTE, URGENTE
    private String status;        // NOUVEAU, AFFECTÉ, EN_COURS, RÉSOLU, CLÔTURÉ, REJETÉ, ROUVERT
    private String photoPath;
    private String afterPhotoPath;
    private int reporterId;
    private int technicianId;
    private int supportCount;
    private String rejectReason;
    private String createdAt;
    private String updatedAt;

    // Optional display fields populated by joins
    private String reporterName;
    private String technicianName;

    public Report() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }

    public String getAfterPhotoPath() { return afterPhotoPath; }
    public void setAfterPhotoPath(String afterPhotoPath) { this.afterPhotoPath = afterPhotoPath; }

    public int getReporterId() { return reporterId; }
    public void setReporterId(int reporterId) { this.reporterId = reporterId; }

    public int getTechnicianId() { return technicianId; }
    public void setTechnicianId(int technicianId) { this.technicianId = technicianId; }

    public int getSupportCount() { return supportCount; }
    public void setSupportCount(int supportCount) { this.supportCount = supportCount; }

    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }

    public String getTechnicianName() { return technicianName; }
    public void setTechnicianName(String technicianName) { this.technicianName = technicianName; }
}
