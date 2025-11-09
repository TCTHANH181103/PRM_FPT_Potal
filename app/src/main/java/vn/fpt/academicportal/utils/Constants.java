package vn.fpt.academicportal.utils;

public class Constants {
    public static final String DB_NAME = "fu_academic_portal.db";
    // Bumped DB version to force onUpgrade to run and create new tables (subjects, class schema changes)
    public static final int DB_VERSION = 4; // bumped to 4 to add start_date to timetable

    // Users
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_ROLE = "role";
    public static final String COL_USER_STATUS = "status";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_HE = "he_code"; // added HE/student code
    public static final String COL_USER_PHONE = "phone"; // added phone
    public static final String COL_USER_DEPARTMENT = "department"; // added department for lecturers

    // Subjects
    public static final String TABLE_SUBJECTS = "subjects";
    public static final String COL_SUBJECT_ID = "subject_id";
    public static final String COL_SUBJECT_CODE = "subject_code";
    public static final String COL_SUBJECT_NAME = "subject_name";
    public static final String COL_SUBJECT_CREDIT = "credit";

    // Classes
    public static final String TABLE_CLASSES = "classes";
    public static final String COL_CLASS_ID = "class_id";
    public static final String COL_CLASS_CODE = "class_code"; // unique per semester
    public static final String COL_CLASS_SUBJECT = "subject_code"; // reference to subject_code
    public static final String COL_CLASS_SEMESTER = "semester";
    public static final String COL_CLASS_CAPACITY = "capacity";
    public static final String COL_CLASS_STATUS = "status"; // OPEN/CLOSED
    public static final String COL_CLASS_LECTURER_ID = "lecturer_id";

    // Class capacity rules
    public static final int CLASS_MIN_CAPACITY = 25;
    public static final int CLASS_MAX_CAPACITY = 500; // reasonable upper bound; adjust per school rules

    // Timetable
    public static final String TABLE_TIMETABLE = "timetable";
    public static final String COL_TIMETABLE_ID = "timetable_id";
    public static final String COL_TIMETABLE_CLASS_ID = "class_id";
    public static final String COL_TIMETABLE_DAY = "day";
    public static final String COL_TIMETABLE_START = "start_time";
    public static final String COL_TIMETABLE_END = "end_time";
    public static final String COL_TIMETABLE_ROOM = "room";
    public static final String COL_TIMETABLE_WEEK_START = "week_start"; // added week range support
    public static final String COL_TIMETABLE_WEEK_END = "week_end";
    public static final String COL_TIMETABLE_START_DATE = "start_date"; // ngày bắt đầu học kỳ (timestamp)

    // Attendance
    public static final String TABLE_ATTENDANCE = "attendance";
    public static final String COL_ATT_ID = "att_id";
    public static final String COL_ATT_TIMETABLE_ID = "timetable_id";
    public static final String COL_ATT_STUDENT_ID = "student_id";
    public static final String COL_ATT_STATUS = "status"; // 0 absent,1 present,2 not yet
    public static final String COL_ATT_TIMESTAMP = "timestamp";
    public static final String COL_ATT_CLASS_DATE = "class_date"; // ngày học cụ thể (timestamp)
}
