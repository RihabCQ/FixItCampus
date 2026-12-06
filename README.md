# FixIt Campus

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java%2011-ED8B00?logo=openjdk&logoColor=white)
![UI](https://img.shields.io/badge/UI-XML%20%26%20Material%203-2463A6)
![Database](https://img.shields.io/badge/Database-SQLite%20(Offline)-003B57?logo=sqlite&logoColor=white)
![MinSDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-blue)

**FixIt Campus** is a native Android application built in **Java**, **XML**, and **SQLite** for reporting, tracking, and resolving campus maintenance and technical incidents (electricity, plumbing, IT, furniture, air conditioning, and safety). Designed with a clean Material Design interface and a beginner-friendly architecture, it works **100% offline** using a local SQLite database.

---

## Languages & Technologies Used

| Category | Technology |
| :--- | :--- |
| **Programming Language** | Java (Java 11) |
| **UI & Styling** | XML Layouts, Material Design Components, Vector Drawables |
| **Local Database** | SQLite via `SQLiteOpenHelper` (`DatabaseHelper.java`) |
| **Lists & Cards** | `RecyclerView` & `CardView` |
| **Navigation** | Explicit `Intent` navigation & `BottomNavigationView` |
| **Media & Photos** | Android Photo Picker (`PickVisualMedia`), Camera (`TakePicture` + `FileProvider`), JPEG compression |
| **Security** | SHA-256 password hashing (`MessageDigest`) & `SharedPreferences` session management |

---

## Key Features by Role

### Student / Regular User (`USER`)
- Register and log in locally with SHA-256 hashed passwords.
- Browse campus reports on **Accueil**, search by keyword, and filter by status.
- Create new reports with interactive **Category cards**, **Building** & **Room** dropdowns, **Priority**, description, and **Camera / Gallery** photo upload.
- View full report details, status timeline, technician comments, add comments, and upvote with **+1**.
- Confirm resolution (`CLÔTURÉ`) or reopen (`ROUVERT`) a resolved report.
- View personal reports, read/unread notifications, and edit profile.

### Technician (`TECHNICIAN`)
- View assigned tasks filtered by status with urgent red indicators.
- Start interventions (`EN_COURS`), add intervention notes, attach an after-intervention photo, and mark tasks as **RÉSOLU**.
- View full intervention history and notifications.

### Administrator (`ADMIN`)
- View live dashboard statistics (Total, Active Urgent, New, Resolved/Closed).
- Validate & assign reports to technicians with priority levels, or reject reports with a reason.
- Manage user accounts (change roles between `USER`, `TECHNICIAN`, `ADMIN` and activate/deactivate accounts).
- Manage campus **Categories**, **Buildings**, and **Rooms**.

---

## Report Lifecycle & Priorities

- **Lifecycle:** `NOUVEAU` → `AFFECTÉ` → `EN_COURS` → `RÉSOLU` → `CLÔTURÉ`
- **Additional Statuses:** `REJETÉ`, `ROUVERT`
- **Priorities:** `FAIBLE`, `MOYENNE`, `HAUTE`, `URGENTE` (highlighted with a red badge)

---

## SQLite Database Schema (`DatabaseHelper.java`)

All data is stored offline in `fixit_campus.db` across **8 relational tables** with foreign keys and SQLite transactions:
1. `users` — user profiles, SHA-256 hashed passwords, roles, and active status
2. `reports` — incident details, priority, status, local photo paths, and support count
3. `comments` — user and technician comments linked to reports
4. `status_history` — audit trail of every status transition
5. `categories` — incident categories
6. `notifications` — read/unread notifications per user
7. `buildings` — campus buildings
8. `rooms` — rooms linked to each building

---

## Project Structure

```text
FixItCampus/
├── app/src/main/
│   ├── java/com/fixitcampus/
│   │   ├── MainActivity.java               # Splash & role-based router
│   │   ├── LoginActivity.java              # Login + demo quick-fill
│   │   ├── RegisterActivity.java           # User registration
│   │   ├── HomeActivity.java               # Campus feed, search, filters, FAB
│   │   ├── NewReportActivity.java          # Create report with photo & location
│   │   ├── MyReportsActivity.java          # Personal reports
│   │   ├── ReportDetailActivity.java       # Details, timeline, +1, comments
│   │   ├── NotificationsActivity.java      # Read/unread notifications
│   │   ├── ProfileActivity.java            # Edit profile & logout
│   │   ├── TechnicianTasksActivity.java    # Assigned technician tasks
│   │   ├── InterventionActivity.java       # Update status & after-photo
│   │   ├── AdminDashboardActivity.java     # Live statistics dashboard
│   │   ├── ManageReportsActivity.java      # Assign, prioritize, or reject
│   │   ├── ManageUsersActivity.java        # Roles & account activation
│   │   ├── ManageCategoriesActivity.java   # Categories, buildings & rooms
│   │   ├── DatabaseHelper.java             # Central SQLiteOpenHelper
│   │   ├── SessionManager.java             # SharedPreferences session
│   │   ├── UiHelper.java                   # Status badges & image compression
│   │   └── ...                             # Models & RecyclerView Adapters
│   ├── res/
│   │   ├── layout/                         # 15 activity layouts + 4 item layouts
│   │   ├── drawable/                       # Vector icons & rounded drawables
│   │   ├── menu/                           # Role-specific bottom navigation
│   │   └── values/                         # colors.xml, dimens.xml, strings.xml, themes.xml
│   └── AndroidManifest.xml
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## How to Run the Project in Android Studio

1. **Clone the repository:**
   ```bash
   git clone https://github.com/RihabCQ/FixItCampus.git
   ```
2. **Open in Android Studio:**
   - Launch **Android Studio** → **File > Open...** → select the cloned `FixItCampus` folder.
   - Wait for **Gradle Sync** to finish.
   - *(If you get a `jlink.exe` error, go to **Settings > Build, Execution, Deployment > Build Tools > Gradle**, set **Gradle JVM criteria > Version** to `21` or `17` and **Vendor** to `JetBrains`, then sync again.)*
3. **Run on Emulator or Device:**
   - Start an Android Emulator (API 24+) from **Device Manager** or connect a phone with USB Debugging enabled.
   - Click the green **Run** button (**▶**) or press `Shift + F10`.

---

## How to Test Each User Role

All demonstration accounts are seeded automatically on first launch (password: **`123456`**). You can also tap the quick-fill buttons on the Login screen:

| Role | Email | Password | What to Test |
| :--- | :--- | :--- | :--- |
| **Student (`USER`)** | `student@fixitcampus.com` | `123456` | Search/filter reports, tap **+** to create a report with photo, tap a report to **+1** & comment, confirm or reopen a `RÉSOLU` report. |
| **Technician (`TECHNICIAN`)** | `technician@fixitcampus.com` | `123456` | View assigned tasks, start intervention (`EN_COURS`), add description & after-photo, mark as `RÉSOLU`. |
| **Admin (`ADMIN`)** | `admin@fixitcampus.com` | `123456` | View dashboard stats, assign reports to technicians with priority, reject reports, manage users/roles, manage categories/buildings/rooms. |
