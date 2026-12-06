package com.fixitcampus;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Central SQLite database helper for FixIt Campus.
 * Manages all 8 tables, demo data initialization, and CRUD operations.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "fixit_campus.db";
    private static final int DATABASE_VERSION = 1;

    // Table names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_REPORTS = "reports";
    private static final String TABLE_COMMENTS = "comments";
    private static final String TABLE_STATUS_HISTORY = "status_history";
    private static final String TABLE_CATEGORIES = "categories";
    private static final String TABLE_NOTIFICATIONS = "notifications";
    private static final String TABLE_BUILDINGS = "buildings";
    private static final String TABLE_ROOMS = "rooms";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. users table
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "fullName TEXT NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL, " +
                "role TEXT NOT NULL DEFAULT 'USER', " +
                "phone TEXT, " +
                "speciality TEXT, " +
                "active INTEGER NOT NULL DEFAULT 1)");

        // 2. reports table
        db.execSQL("CREATE TABLE " + TABLE_REPORTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "building TEXT NOT NULL, " +
                "room TEXT NOT NULL, " +
                "priority TEXT NOT NULL DEFAULT 'MOYENNE', " +
                "status TEXT NOT NULL DEFAULT 'NOUVEAU', " +
                "photoPath TEXT, " +
                "afterPhotoPath TEXT, " +
                "reporterId INTEGER NOT NULL, " +
                "technicianId INTEGER DEFAULT 0, " +
                "supportCount INTEGER NOT NULL DEFAULT 0, " +
                "rejectReason TEXT, " +
                "createdAt TEXT NOT NULL, " +
                "updatedAt TEXT NOT NULL, " +
                "FOREIGN KEY(reporterId) REFERENCES users(id))");

        // 3. comments table
        db.execSQL("CREATE TABLE " + TABLE_COMMENTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "reportId INTEGER NOT NULL, " +
                "userId INTEGER NOT NULL, " +
                "text TEXT NOT NULL, " +
                "createdAt TEXT NOT NULL, " +
                "FOREIGN KEY(reportId) REFERENCES reports(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(userId) REFERENCES users(id))");

        // 4. status_history table
        db.execSQL("CREATE TABLE " + TABLE_STATUS_HISTORY + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "reportId INTEGER NOT NULL, " +
                "oldStatus TEXT, " +
                "newStatus TEXT NOT NULL, " +
                "changedBy TEXT NOT NULL, " +
                "changedAt TEXT NOT NULL, " +
                "note TEXT, " +
                "FOREIGN KEY(reportId) REFERENCES reports(id) ON DELETE CASCADE)");

        // 5. categories table
        db.execSQL("CREATE TABLE " + TABLE_CATEGORIES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT UNIQUE NOT NULL, " +
                "icon TEXT)");

        // 6. notifications table
        db.execSQL("CREATE TABLE " + TABLE_NOTIFICATIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER NOT NULL, " +
                "title TEXT NOT NULL, " +
                "message TEXT NOT NULL, " +
                "createdAt TEXT NOT NULL, " +
                "isRead INTEGER NOT NULL DEFAULT 0, " +
                "FOREIGN KEY(userId) REFERENCES users(id) ON DELETE CASCADE)");

        // 7. buildings table
        db.execSQL("CREATE TABLE " + TABLE_BUILDINGS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT UNIQUE NOT NULL)");

        // 8. rooms table
        db.execSQL("CREATE TABLE " + TABLE_ROOMS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "buildingId INTEGER NOT NULL, " +
                "name TEXT NOT NULL, " +
                "FOREIGN KEY(buildingId) REFERENCES buildings(id) ON DELETE CASCADE)");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BUILDINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STATUS_HISTORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REPORTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ==================== HELPERS ====================

    /**
     * Hashes a plain-text password using SHA-256 so passwords are never stored in plain text.
     */
    public String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception e) {
            return password;
        }
    }

    public String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        return sdf.format(new Date());
    }

    /**
     * Inserts demo accounts, categories, buildings, rooms, and sample reports on first creation.
     */
    private void seedInitialData(SQLiteDatabase db) {
        String demoHash = hashPassword("123456");
        String now = getCurrentTimestamp();

        // Demo Users
        db.execSQL("INSERT INTO users (fullName, email, password, role, phone, speciality, active) VALUES " +
                "('Sara Benali', 'student@fixitcampus.com', ?, 'USER', '0612345678', '', 1)", new Object[]{demoHash});
        db.execSQL("INSERT INTO users (fullName, email, password, role, phone, speciality, active) VALUES " +
                "('Karim Technicien', 'technician@fixitcampus.com', ?, 'TECHNICIAN', '0623456789', 'Électricité & Informatique', 1)", new Object[]{demoHash});
        db.execSQL("INSERT INTO users (fullName, email, password, role, phone, speciality, active) VALUES " +
                "('Admin Campus', 'admin@fixitcampus.com', ?, 'ADMIN', '0634567890', 'Administration', 1)", new Object[]{demoHash});

        // Categories
        String[] cats = {"Électricité", "Plomberie", "Informatique", "Mobilier", "Climatisation", "Sécurité"};
        for (String c : cats) {
            ContentValues cv = new ContentValues();
            cv.put("name", c);
            cv.put("icon", "ic_category");
            db.insert(TABLE_CATEGORIES, null, cv);
        }

        // Buildings & Rooms
        long b1 = insertBuildingRaw(db, "Bâtiment A - Sciences");
        long b2 = insertBuildingRaw(db, "Bâtiment B - Informatique");
        long b3 = insertBuildingRaw(db, "Bibliothèque Centrale");
        long b4 = insertBuildingRaw(db, "Résidence Universitaire");

        insertRoomRaw(db, b1, "Amphi 1");
        insertRoomRaw(db, b1, "Salle A102");
        insertRoomRaw(db, b1, "Laboratoire Chimie");
        insertRoomRaw(db, b2, "Salle TP Info 1");
        insertRoomRaw(db, b2, "Salle TP Info 2");
        insertRoomRaw(db, b2, "Salle B204");
        insertRoomRaw(db, b3, "Salle de lecture");
        insertRoomRaw(db, b3, "Espace Multimédia");
        insertRoomRaw(db, b4, "Bloc C - Couloir 2");
        insertRoomRaw(db, b4, "Cafétéria");

        // Sample Reports (userId=1 student, technicianId=2 tech, adminId=3)
        db.execSQL("INSERT INTO reports (title, description, category, building, room, priority, status, photoPath, afterPhotoPath, reporterId, technicianId, supportCount, rejectReason, createdAt, updatedAt) VALUES " +
                "('Projecteur en panne en Amphi 1', 'Le vidéoprojecteur ne s''allume plus avant le cours magistral.', 'Informatique', 'Bâtiment A - Sciences', 'Amphi 1', 'URGENTE', 'EN_COURS', '', '', 1, 2, 12, '', ?, ?)",
                new Object[]{now, now});

        db.execSQL("INSERT INTO reports (title, description, category, building, room, priority, status, photoPath, afterPhotoPath, reporterId, technicianId, supportCount, rejectReason, createdAt, updatedAt) VALUES " +
                "('Fuite d''eau dans le couloir', 'Une fuite importante sous le lavabo près de la salle TP Info 1.', 'Plomberie', 'Bâtiment B - Informatique', 'Salle TP Info 1', 'HAUTE', 'AFFECTÉ', '', '', 1, 2, 7, '', ?, ?)",
                new Object[]{now, now});

        db.execSQL("INSERT INTO reports (title, description, category, building, room, priority, status, photoPath, afterPhotoPath, reporterId, technicianId, supportCount, rejectReason, createdAt, updatedAt) VALUES " +
                "('Prise électrique cassée', 'La prise murale près des tables de lecture est endommagée.', 'Électricité', 'Bibliothèque Centrale', 'Salle de lecture', 'MOYENNE', 'NOUVEAU', '', '', 1, 0, 4, '', ?, ?)",
                new Object[]{now, now});

        db.execSQL("INSERT INTO reports (title, description, category, building, room, priority, status, photoPath, afterPhotoPath, reporterId, technicianId, supportCount, rejectReason, createdAt, updatedAt) VALUES " +
                "('Climatisation réparée en B204', 'Le climatiseur faisait un bruit anormal, filtre nettoyé et gaz rechargé.', 'Climatisation', 'Bâtiment B - Informatique', 'Salle B204', 'FAIBLE', 'RÉSOLU', '', '', 1, 2, 3, '', ?, ?)",
                new Object[]{now, now});

        // Sample Status History
        db.execSQL("INSERT INTO status_history (reportId, oldStatus, newStatus, changedBy, changedAt, note) VALUES " +
                "(1, '', 'NOUVEAU', 'Sara Benali', ?, 'Signalement créé')", new Object[]{now});
        db.execSQL("INSERT INTO status_history (reportId, oldStatus, newStatus, changedBy, changedAt, note) VALUES " +
                "(1, 'NOUVEAU', 'AFFECTÉ', 'Admin Campus', ?, 'Assigné à Karim Technicien')", new Object[]{now});
        db.execSQL("INSERT INTO status_history (reportId, oldStatus, newStatus, changedBy, changedAt, note) VALUES " +
                "(1, 'AFFECTÉ', 'EN_COURS', 'Karim Technicien', ?, 'Diagnostic en cours sur la lampe du projecteur')", new Object[]{now});
        db.execSQL("INSERT INTO status_history (reportId, oldStatus, newStatus, changedBy, changedAt, note) VALUES " +
                "(4, 'EN_COURS', 'RÉSOLU', 'Karim Technicien', ?, 'Climatiseur nettoyé et fonctionnel')", new Object[]{now});

        // Sample Comment
        db.execSQL("INSERT INTO comments (reportId, userId, text, createdAt) VALUES " +
                "(1, 2, 'Je suis sur place pour vérifier le câble HDMI et l''alimentation.', ?)", new Object[]{now});

        // Sample Notifications
        db.execSQL("INSERT INTO notifications (userId, title, message, createdAt, isRead) VALUES " +
                "(1, 'Signalement en cours', 'Votre signalement \"Projecteur en panne en Amphi 1\" est en cours de traitement.', ?, 0)", new Object[]{now});
        db.execSQL("INSERT INTO notifications (userId, title, message, createdAt, isRead) VALUES " +
                "(1, 'Signalement résolu', 'Le signalement \"Climatisation réparée en B204\" a été marqué comme résolu. Merci de confirmer.', ?, 0)", new Object[]{now});
        db.execSQL("INSERT INTO notifications (userId, title, message, createdAt, isRead) VALUES " +
                "(2, 'Nouvelle tâche assignée', 'Vous avez été assigné au signalement : Fuite d''eau dans le couloir.', ?, 0)", new Object[]{now});
        db.execSQL("INSERT INTO notifications (userId, title, message, createdAt, isRead) VALUES " +
                "(3, 'Nouveau signalement reçu', 'Prise électrique cassée à la Bibliothèque Centrale.', ?, 0)", new Object[]{now});
    }

    private long insertBuildingRaw(SQLiteDatabase db, String name) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        return db.insert(TABLE_BUILDINGS, null, cv);
    }

    private void insertRoomRaw(SQLiteDatabase db, long buildingId, String name) {
        ContentValues cv = new ContentValues();
        cv.put("buildingId", buildingId);
        cv.put("name", name);
        db.insert(TABLE_ROOMS, null, cv);
    }

    // ==================== USERS & AUTH ====================

    public long insertUser(User user, String plainPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("fullName", user.getFullName());
        cv.put("email", user.getEmail().trim().toLowerCase());
        cv.put("password", hashPassword(plainPassword));
        cv.put("role", user.getRole() != null ? user.getRole() : "USER");
        cv.put("phone", user.getPhone() != null ? user.getPhone() : "");
        cv.put("speciality", user.getSpeciality() != null ? user.getSpeciality() : "");
        cv.put("active", 1);
        return db.insert(TABLE_USERS, null, cv);
    }

    public User checkLogin(String email, String plainPassword) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashed = hashPassword(plainPassword);
        Cursor cursor = db.rawQuery(
                "SELECT id, fullName, email, role, phone, speciality, active FROM users WHERE email = ? AND password = ?",
                new String[]{email.trim().toLowerCase(), hashed}
        );
        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        return user;
    }

    public User getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, fullName, email, role, phone, speciality, active FROM users WHERE email = ?",
                new String[]{email.trim().toLowerCase()}
        );
        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        return user;
    }

    public User getUserById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, fullName, email, role, phone, speciality, active FROM users WHERE id = ?",
                new String[]{String.valueOf(id)}
        );
        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        return user;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, fullName, email, role, phone, speciality, active FROM users ORDER BY id ASC", null);
        while (cursor.moveToNext()) {
            list.add(cursorToUser(cursor));
        }
        cursor.close();
        return list;
    }

    public List<User> getAllTechnicians() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, fullName, email, role, phone, speciality, active FROM users WHERE role = 'TECHNICIAN' AND active = 1 ORDER BY fullName ASC",
                null
        );
        while (cursor.moveToNext()) {
            list.add(cursorToUser(cursor));
        }
        cursor.close();
        return list;
    }

    public boolean updateUserProfile(int userId, String fullName, String phone, String speciality) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("fullName", fullName);
        cv.put("phone", phone);
        cv.put("speciality", speciality);
        return db.update(TABLE_USERS, cv, "id = ?", new String[]{String.valueOf(userId)}) > 0;
    }

    public boolean updateUserRole(int userId, String newRole) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("role", newRole);
        return db.update(TABLE_USERS, cv, "id = ?", new String[]{String.valueOf(userId)}) > 0;
    }

    public boolean updateUserActive(int userId, int active) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("active", active);
        return db.update(TABLE_USERS, cv, "id = ?", new String[]{String.valueOf(userId)}) > 0;
    }

    private User cursorToUser(Cursor c) {
        return new User(
                c.getInt(0),
                c.getString(1),
                c.getString(2),
                c.getString(3),
                c.getString(4),
                c.getString(5),
                c.getInt(6)
        );
    }

    // ==================== REPORTS ====================

    public long insertReport(Report report) {
        SQLiteDatabase db = this.getWritableDatabase();
        String now = getCurrentTimestamp();
        long reportId = -1;

        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put("title", report.getTitle());
            cv.put("description", report.getDescription());
            cv.put("category", report.getCategory());
            cv.put("building", report.getBuilding());
            cv.put("room", report.getRoom());
            cv.put("priority", report.getPriority() != null ? report.getPriority() : "MOYENNE");
            cv.put("status", "NOUVEAU");
            cv.put("photoPath", report.getPhotoPath() != null ? report.getPhotoPath() : "");
            cv.put("afterPhotoPath", "");
            cv.put("reporterId", report.getReporterId());
            cv.put("technicianId", 0);
            cv.put("supportCount", 1);
            cv.put("rejectReason", "");
            cv.put("createdAt", now);
            cv.put("updatedAt", now);

            reportId = db.insert(TABLE_REPORTS, null, cv);

            if (reportId > 0) {
                User reporter = getUserById(report.getReporterId());
                String reporterName = reporter != null ? reporter.getFullName() : "Utilisateur";

                ContentValues hist = new ContentValues();
                hist.put("reportId", reportId);
                hist.put("oldStatus", "");
                hist.put("newStatus", "NOUVEAU");
                hist.put("changedBy", reporterName);
                hist.put("changedAt", now);
                hist.put("note", "Signalement soumis");
                db.insert(TABLE_STATUS_HISTORY, null, hist);

                // Notify all admins
                Cursor adminCursor = db.rawQuery("SELECT id FROM users WHERE role = 'ADMIN' AND active = 1", null);
                while (adminCursor.moveToNext()) {
                    ContentValues notif = new ContentValues();
                    notif.put("userId", adminCursor.getInt(0));
                    notif.put("title", "Nouveau signalement");
                    notif.put("message", report.getTitle() + " (" + report.getBuilding() + ")");
                    notif.put("createdAt", now);
                    notif.put("isRead", 0);
                    db.insert(TABLE_NOTIFICATIONS, null, notif);
                }
                adminCursor.close();
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return reportId;
    }

    public List<Report> getAllReports() {
        return searchAndFilterReports("", "TOUS", 0, 0);
    }

    public List<Report> getReportsByUser(int userId) {
        return searchAndFilterReports("", "TOUS", userId, 0);
    }

    public List<Report> getReportsByTechnician(int technicianId) {
        return searchAndFilterReports("", "TOUS", 0, technicianId);
    }

    public List<Report> searchAndFilterReports(String query, String statusFilter, int reporterId, int technicianId) {
        List<Report> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder sql = new StringBuilder(
                "SELECT r.*, u1.fullName AS reporterName, u2.fullName AS techName " +
                "FROM reports r " +
                "LEFT JOIN users u1 ON r.reporterId = u1.id " +
                "LEFT JOIN users u2 ON r.technicianId = u2.id " +
                "WHERE 1=1 "
        );
        List<String> args = new ArrayList<>();

        if (reporterId > 0) {
            sql.append("AND r.reporterId = ? ");
            args.add(String.valueOf(reporterId));
        }
        if (technicianId > 0) {
            sql.append("AND r.technicianId = ? ");
            args.add(String.valueOf(technicianId));
        }
        if (statusFilter != null && !statusFilter.equals("TOUS") && !statusFilter.isEmpty()) {
            sql.append("AND r.status = ? ");
            args.add(statusFilter);
        }
        if (query != null && !query.trim().isEmpty()) {
            String q = "%" + query.trim() + "%";
            sql.append("AND (r.title LIKE ? OR r.description LIKE ? OR r.building LIKE ? OR r.room LIKE ? OR r.category LIKE ?) ");
            args.add(q);
            args.add(q);
            args.add(q);
            args.add(q);
            args.add(q);
        }

        sql.append("ORDER BY r.id DESC");

        Cursor cursor = db.rawQuery(sql.toString(), args.toArray(new String[0]));
        while (cursor.moveToNext()) {
            list.add(cursorToReport(cursor));
        }
        cursor.close();
        return list;
    }

    public Report getReportById(int reportId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT r.*, u1.fullName AS reporterName, u2.fullName AS techName " +
                "FROM reports r " +
                "LEFT JOIN users u1 ON r.reporterId = u1.id " +
                "LEFT JOIN users u2 ON r.technicianId = u2.id " +
                "WHERE r.id = ?",
                new String[]{String.valueOf(reportId)}
        );
        Report report = null;
        if (cursor.moveToFirst()) {
            report = cursorToReport(cursor);
        }
        cursor.close();
        return report;
    }

    public boolean updateReportStatus(int reportId, String newStatus, String changedBy, String note, String afterPhotoPath) {
        SQLiteDatabase db = this.getWritableDatabase();
        Report existing = getReportById(reportId);
        if (existing == null) return false;

        String now = getCurrentTimestamp();
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put("status", newStatus);
            cv.put("updatedAt", now);
            if (afterPhotoPath != null && !afterPhotoPath.isEmpty()) {
                cv.put("afterPhotoPath", afterPhotoPath);
            }
            db.update(TABLE_REPORTS, cv, "id = ?", new String[]{String.valueOf(reportId)});

            ContentValues hist = new ContentValues();
            hist.put("reportId", reportId);
            hist.put("oldStatus", existing.getStatus());
            hist.put("newStatus", newStatus);
            hist.put("changedBy", changedBy);
            hist.put("changedAt", now);
            hist.put("note", note != null ? note : "");
            db.insert(TABLE_STATUS_HISTORY, null, hist);

            ContentValues notif = new ContentValues();
            notif.put("userId", existing.getReporterId());
            notif.put("title", "Statut mis à jour : " + newStatus);
            notif.put("message", "Le signalement \"" + existing.getTitle() + "\" est maintenant " + newStatus + ".");
            notif.put("createdAt", now);
            notif.put("isRead", 0);
            db.insert(TABLE_NOTIFICATIONS, null, notif);

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public boolean assignTechnician(int reportId, int technicianId, String priority, String adminName) {
        SQLiteDatabase db = this.getWritableDatabase();
        Report existing = getReportById(reportId);
        User tech = getUserById(technicianId);
        if (existing == null || tech == null) return false;

        String now = getCurrentTimestamp();
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put("technicianId", technicianId);
            cv.put("priority", priority);
            cv.put("status", "AFFECTÉ");
            cv.put("updatedAt", now);
            db.update(TABLE_REPORTS, cv, "id = ?", new String[]{String.valueOf(reportId)});

            ContentValues hist = new ContentValues();
            hist.put("reportId", reportId);
            hist.put("oldStatus", existing.getStatus());
            hist.put("newStatus", "AFFECTÉ");
            hist.put("changedBy", adminName);
            hist.put("changedAt", now);
            hist.put("note", "Assigné à " + tech.getFullName() + " (Priorité : " + priority + ")");
            db.insert(TABLE_STATUS_HISTORY, null, hist);

            // Notify technician
            ContentValues notifTech = new ContentValues();
            notifTech.put("userId", technicianId);
            notifTech.put("title", "Nouvelle tâche assignée");
            notifTech.put("message", existing.getTitle() + " - Priorité " + priority);
            notifTech.put("createdAt", now);
            notifTech.put("isRead", 0);
            db.insert(TABLE_NOTIFICATIONS, null, notifTech);

            // Notify reporter
            ContentValues notifUser = new ContentValues();
            notifUser.put("userId", existing.getReporterId());
            notifUser.put("title", "Signalement affecté");
            notifUser.put("message", "Votre signalement \"" + existing.getTitle() + "\" a été assigné à " + tech.getFullName() + ".");
            notifUser.put("createdAt", now);
            notifUser.put("isRead", 0);
            db.insert(TABLE_NOTIFICATIONS, null, notifUser);

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public boolean rejectReport(int reportId, String reason, String adminName) {
        SQLiteDatabase db = this.getWritableDatabase();
        Report existing = getReportById(reportId);
        if (existing == null) return false;

        String now = getCurrentTimestamp();
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put("status", "REJETÉ");
            cv.put("rejectReason", reason);
            cv.put("updatedAt", now);
            db.update(TABLE_REPORTS, cv, "id = ?", new String[]{String.valueOf(reportId)});

            ContentValues hist = new ContentValues();
            hist.put("reportId", reportId);
            hist.put("oldStatus", existing.getStatus());
            hist.put("newStatus", "REJETÉ");
            hist.put("changedBy", adminName);
            hist.put("changedAt", now);
            hist.put("note", "Motif : " + reason);
            db.insert(TABLE_STATUS_HISTORY, null, hist);

            ContentValues notif = new ContentValues();
            notif.put("userId", existing.getReporterId());
            notif.put("title", "Signalement rejeté");
            notif.put("message", "\"" + existing.getTitle() + "\" rejeté : " + reason);
            notif.put("createdAt", now);
            notif.put("isRead", 0);
            db.insert(TABLE_NOTIFICATIONS, null, notif);

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public boolean incrementSupportCount(int reportId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE reports SET supportCount = supportCount + 1 WHERE id = ?", new Object[]{reportId});
        return true;
    }

    public boolean deleteReport(int reportId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_REPORTS, "id = ?", new String[]{String.valueOf(reportId)}) > 0;
    }

    private Report cursorToReport(Cursor c) {
        Report r = new Report();
        r.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        r.setTitle(c.getString(c.getColumnIndexOrThrow("title")));
        r.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
        r.setCategory(c.getString(c.getColumnIndexOrThrow("category")));
        r.setBuilding(c.getString(c.getColumnIndexOrThrow("building")));
        r.setRoom(c.getString(c.getColumnIndexOrThrow("room")));
        r.setPriority(c.getString(c.getColumnIndexOrThrow("priority")));
        r.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
        r.setPhotoPath(c.getString(c.getColumnIndexOrThrow("photoPath")));
        r.setAfterPhotoPath(c.getString(c.getColumnIndexOrThrow("afterPhotoPath")));
        r.setReporterId(c.getInt(c.getColumnIndexOrThrow("reporterId")));
        r.setTechnicianId(c.getInt(c.getColumnIndexOrThrow("technicianId")));
        r.setSupportCount(c.getInt(c.getColumnIndexOrThrow("supportCount")));
        r.setRejectReason(c.getString(c.getColumnIndexOrThrow("rejectReason")));
        r.setCreatedAt(c.getString(c.getColumnIndexOrThrow("createdAt")));
        r.setUpdatedAt(c.getString(c.getColumnIndexOrThrow("updatedAt")));
        int repIdx = c.getColumnIndex("reporterName");
        if (repIdx != -1) r.setReporterName(c.getString(repIdx));
        int techIdx = c.getColumnIndex("techName");
        if (techIdx != -1) r.setTechnicianName(c.getString(techIdx));
        return r;
    }

    // ==================== COMMENTS & HISTORY ====================

    public long insertComment(int reportId, int userId, String text) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("reportId", reportId);
        cv.put("userId", userId);
        cv.put("text", text);
        cv.put("createdAt", getCurrentTimestamp());
        return db.insert(TABLE_COMMENTS, null, cv);
    }

    public List<Comment> getComments(int reportId) {
        List<Comment> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT cm.id, cm.reportId, cm.userId, u.fullName, u.role, cm.text, cm.createdAt " +
                "FROM comments cm JOIN users u ON cm.userId = u.id " +
                "WHERE cm.reportId = ? ORDER BY cm.id ASC",
                new String[]{String.valueOf(reportId)}
        );
        while (c.moveToNext()) {
            Comment cm = new Comment();
            cm.setId(c.getInt(0));
            cm.setReportId(c.getInt(1));
            cm.setUserId(c.getInt(2));
            cm.setUserName(c.getString(3));
            cm.setUserRole(c.getString(4));
            cm.setText(c.getString(5));
            cm.setCreatedAt(c.getString(6));
            list.add(cm);
        }
        c.close();
        return list;
    }

    public List<StatusHistory> getStatusHistory(int reportId) {
        List<StatusHistory> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, reportId, oldStatus, newStatus, changedBy, changedAt, note " +
                "FROM status_history WHERE reportId = ? ORDER BY id ASC",
                new String[]{String.valueOf(reportId)}
        );
        while (c.moveToNext()) {
            StatusHistory sh = new StatusHistory();
            sh.setId(c.getInt(0));
            sh.setReportId(c.getInt(1));
            sh.setOldStatus(c.getString(2));
            sh.setNewStatus(c.getString(3));
            sh.setChangedBy(c.getString(4));
            sh.setChangedAt(c.getString(5));
            sh.setNote(c.getString(6));
            list.add(sh);
        }
        c.close();
        return list;
    }

    // ==================== NOTIFICATIONS ====================

    public long insertNotification(int userId, String title, String message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("userId", userId);
        cv.put("title", title);
        cv.put("message", message);
        cv.put("createdAt", getCurrentTimestamp());
        cv.put("isRead", 0);
        return db.insert(TABLE_NOTIFICATIONS, null, cv);
    }

    public List<NotificationItem> getNotifications(int userId) {
        List<NotificationItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, userId, title, message, createdAt, isRead FROM notifications WHERE userId = ? ORDER BY id DESC",
                new String[]{String.valueOf(userId)}
        );
        while (c.moveToNext()) {
            NotificationItem item = new NotificationItem();
            item.setId(c.getInt(0));
            item.setUserId(c.getInt(1));
            item.setTitle(c.getString(2));
            item.setMessage(c.getString(3));
            item.setCreatedAt(c.getString(4));
            item.setIsRead(c.getInt(5));
            list.add(item);
        }
        c.close();
        return list;
    }

    public void updateNotificationRead(int notificationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("isRead", 1);
        db.update(TABLE_NOTIFICATIONS, cv, "id = ?", new String[]{String.valueOf(notificationId)});
    }

    public void markAllNotificationsRead(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("isRead", 1);
        db.update(TABLE_NOTIFICATIONS, cv, "userId = ?", new String[]{String.valueOf(userId)});
    }

    // ==================== CATEGORIES, BUILDINGS, ROOMS ====================

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, name, icon FROM categories ORDER BY name ASC", null);
        while (c.moveToNext()) {
            list.add(new Category(c.getInt(0), c.getString(1), c.getString(2)));
        }
        c.close();
        return list;
    }

    public long insertCategory(String name, String icon) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        cv.put("icon", icon);
        return db.insert(TABLE_CATEGORIES, null, cv);
    }

    public boolean deleteCategory(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_CATEGORIES, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public List<String> getAllBuildingNames() {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT name FROM buildings ORDER BY name ASC", null);
        while (c.moveToNext()) {
            list.add(c.getString(0));
        }
        c.close();
        return list;
    }

    public List<Category> getAllBuildings() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, name FROM buildings ORDER BY name ASC", null);
        while (c.moveToNext()) {
            list.add(new Category(c.getInt(0), c.getString(1), ""));
        }
        c.close();
        return list;
    }

    public long insertBuilding(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        return db.insert(TABLE_BUILDINGS, null, cv);
    }

    public boolean deleteBuilding(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_BUILDINGS, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public List<String> getRoomsByBuildingName(String buildingName) {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT r.name FROM rooms r JOIN buildings b ON r.buildingId = b.id WHERE b.name = ? ORDER BY r.name ASC",
                new String[]{buildingName}
        );
        while (c.moveToNext()) {
            list.add(c.getString(0));
        }
        c.close();
        return list;
    }

    public List<Category> getAllRoomsWithBuilding() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT r.id, b.name || ' - ' || r.name FROM rooms r JOIN buildings b ON r.buildingId = b.id ORDER BY b.name, r.name",
                null
        );
        while (c.moveToNext()) {
            list.add(new Category(c.getInt(0), c.getString(1), ""));
        }
        c.close();
        return list;
    }

    public long insertRoom(int buildingId, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("buildingId", buildingId);
        cv.put("name", name.trim());
        return db.insert(TABLE_ROOMS, null, cv);
    }

    public boolean deleteRoom(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_ROOMS, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    // ==================== STATS FOR ADMIN ====================

    public int getTotalReportCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM reports", null);
        int count = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return count;
    }

    public int getReportCountByStatus(String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM reports WHERE status = ?", new String[]{status});
        int count = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return count;
    }

    public int getUrgentReportCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM reports WHERE priority = 'URGENTE' AND status != 'CLÔTURÉ' AND status != 'REJETÉ'", null);
        int count = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return count;
    }
}
