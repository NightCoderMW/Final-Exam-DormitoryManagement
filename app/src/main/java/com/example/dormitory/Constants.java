package com.example.dormitory;

/** Central place for Firestore collection names, intent extras and fixed lists. */
public final class Constants {
    private Constants() {}

    // ---- Firestore collections ----
    public static final String COL_STUDENTS = "Students";
    public static final String COL_ROOMS = "Rooms";
    public static final String COL_SCHEDULES = "Schedules";
    public static final String COL_MOVING_IN = "MovingIn";
    public static final String COL_MOVING_OUT = "MovingOut";

    // ---- Intent extras ----
    public static final String EXTRA_UID = "uid";
    public static final String EXTRA_STUDENT_ID = "studentId";
    public static final String EXTRA_ROOM_ID = "roomId";
    public static final String EXTRA_SCHEDULE_ID = "scheduleId";
    public static final String EXTRA_MOVING_IN_ID = "movingInId";

    // ---- Roles ----
    public static final String ROLE_ADMIN = "Admin";
    public static final String ROLE_STUDENT = "Student";

    // ---- Admin contact (CHANGE THESE to your real admin contact) ----
    public static final String ADMIN_WHATSAPP = "6281234567890"; // international format, no "+"
    public static final String ADMIN_EMAIL = "admin@dorm.ac.id";

    // ---- Business rules ----
    public static final int MAX_BOOKINGS_PER_SLOT = 3;
    public static final int DAMAGE_THRESHOLD = 70; // score below this = "Damaged"

    // ---- Spinner data ----
    public static final String[] MAJORS = {"Informatics", "Information System", "Business Administration",
            "Management", "Accounting", "Mechanical Engineering", "Industrial Engineering", "Communications", "International Relations"};
    public static final String[] BATCHES = {"2025", "2026"};
    public static final String[] TIME_SLOTS = {"09:00 - 11:00", "13:00 - 15:00", "15:00 - 17:00"};
    public static final String[] ROOM_FILTERS = {"All", "Single", "Shared"};
    public static final String[] ROOM_TYPES = {"Single", "Shared"};
    public static final String[] GENDER_LOCKS = {"None", "Male", "Female"};
    public static final String[] ROLES = {"Student", "Admin"};
    public static final String[] SCHEDULE_STATUSES = {"Booked", "Completed"};
}
