package vn.fpt.academicportal.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import vn.fpt.academicportal.utils.Constants;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, vn.fpt.academicportal.utils.Constants.DB_NAME, null, vn.fpt.academicportal.utils.Constants.DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + vn.fpt.academicportal.utils.Constants.TABLE_USERS + " (" +
                vn.fpt.academicportal.utils.Constants.COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + " TEXT UNIQUE, " +
                vn.fpt.academicportal.utils.Constants.COL_USER_HE + " TEXT UNIQUE, " +
                vn.fpt.academicportal.utils.Constants.COL_USER_NAME + " TEXT, " +
                vn.fpt.academicportal.utils.Constants.COL_USER_ROLE + " TEXT, " +
                vn.fpt.academicportal.utils.Constants.COL_USER_STATUS + " INTEGER DEFAULT 1, " +
                vn.fpt.academicportal.utils.Constants.COL_USER_PASSWORD + " TEXT, " +
                vn.fpt.academicportal.utils.Constants.COL_USER_PHONE + " TEXT, " +
                vn.fpt.academicportal.utils.Constants.COL_USER_DEPARTMENT + " TEXT" +
                ")");

        db.execSQL("CREATE TABLE " + vn.fpt.academicportal.utils.Constants.TABLE_CLASSES + " (" +
                vn.fpt.academicportal.utils.Constants.COL_CLASS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                vn.fpt.academicportal.utils.Constants.COL_CLASS_CODE + " TEXT, " +
                vn.fpt.academicportal.utils.Constants.COL_CLASS_SUBJECT + " TEXT, " +
                vn.fpt.academicportal.utils.Constants.COL_CLASS_SEMESTER + " TEXT, " +
                vn.fpt.academicportal.utils.Constants.COL_CLASS_CAPACITY + " INTEGER, " +
                vn.fpt.academicportal.utils.Constants.COL_CLASS_STATUS + " TEXT DEFAULT 'OPEN', " +
                vn.fpt.academicportal.utils.Constants.COL_CLASS_LECTURER_ID + " INTEGER" +
                ")");

        // Subjects table
        db.execSQL("CREATE TABLE IF NOT EXISTS " + vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS + " (" +
                vn.fpt.academicportal.utils.Constants.COL_SUBJECT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE + " TEXT UNIQUE, " +
                vn.fpt.academicportal.utils.Constants.COL_SUBJECT_NAME + " TEXT, " +
                vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CREDIT + " INTEGER" +
                ")");

        db.execSQL("CREATE TABLE " + vn.fpt.academicportal.utils.Constants.TABLE_TIMETABLE + " (" +
                vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_CLASS_ID + " INTEGER, " +
                vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_DAY + " INTEGER, " +
                vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START + " INTEGER, " +
                vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_END + " INTEGER, " +
                vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ROOM + " TEXT, " +
                vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_START + " INTEGER, " +
                vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_END + " INTEGER, " +
                vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START_DATE + " INTEGER" +
                ")");

        db.execSQL("CREATE TABLE " + vn.fpt.academicportal.utils.Constants.TABLE_ATTENDANCE + " (" +
                vn.fpt.academicportal.utils.Constants.COL_ATT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                vn.fpt.academicportal.utils.Constants.COL_ATT_TIMETABLE_ID + " INTEGER, " +
                vn.fpt.academicportal.utils.Constants.COL_ATT_STUDENT_ID + " INTEGER, " +
                vn.fpt.academicportal.utils.Constants.COL_ATT_STATUS + " INTEGER, " +
                vn.fpt.academicportal.utils.Constants.COL_ATT_TIMESTAMP + " INTEGER, " +
                vn.fpt.academicportal.utils.Constants.COL_ATT_CLASS_DATE + " INTEGER" +
                ")");

        // class_lecturers mapping: class_id -> lecturer_user_id
        db.execSQL("CREATE TABLE IF NOT EXISTS class_lecturers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "class_id INTEGER, " +
                "lecturer_id INTEGER" +
                ")");

        // class_enrollments mapping: class_id -> student_user_id
        db.execSQL("CREATE TABLE IF NOT EXISTS class_enrollments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "class_id INTEGER, " +
                "student_id INTEGER" +
                ")");

        // Ensure default admin account exists
        ensureDefaultAdmin(db);
    }

    // Ensure schema for users table contains new columns on DB open (helpful for upgrades where version didn't change)
    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        ensureUserColumns(db);
        // ensure subjects table and class columns exist on open (helpful when upgrade not performed)
        ensureSchema(db);
    }

    // Check if a table exists
    private boolean tableExists(SQLiteDatabase db, String tableName) {
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?", new String[]{tableName});
            boolean exists = c != null && c.getCount() > 0;
            return exists;
        } catch (Exception ignored) {
            return false;
        } finally {
            if (c != null) c.close();
        }
    }

    // Ensure subjects table and new class columns exist
    private void ensureSchema(SQLiteDatabase db) {
        try {
            if (!tableExists(db, vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS)) {
                db.execSQL("CREATE TABLE " + vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS + " (" +
                        vn.fpt.academicportal.utils.Constants.COL_SUBJECT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE + " TEXT UNIQUE, " +
                        vn.fpt.academicportal.utils.Constants.COL_SUBJECT_NAME + " TEXT, " +
                        vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CREDIT + " INTEGER" +
                        ")");
            }
        } catch (Exception ex) {
            // ignore - best effort
        }

        final String table = vn.fpt.academicportal.utils.Constants.TABLE_CLASSES;
        try {
            if (!columnExists(db, table, vn.fpt.academicportal.utils.Constants.COL_CLASS_SEMESTER)) {
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + vn.fpt.academicportal.utils.Constants.COL_CLASS_SEMESTER + " TEXT");
            }
        } catch (Exception ignored) {}
        try {
            if (!columnExists(db, table, vn.fpt.academicportal.utils.Constants.COL_CLASS_CAPACITY)) {
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + vn.fpt.academicportal.utils.Constants.COL_CLASS_CAPACITY + " INTEGER");
            }
        } catch (Exception ignored) {}
        try {
            if (!columnExists(db, table, vn.fpt.academicportal.utils.Constants.COL_CLASS_STATUS)) {
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + vn.fpt.academicportal.utils.Constants.COL_CLASS_STATUS + " TEXT DEFAULT 'OPEN'");
            }
        } catch (Exception ignored) {}
        try {
            if (!columnExists(db, table, vn.fpt.academicportal.utils.Constants.COL_CLASS_SUBJECT)) {
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + vn.fpt.academicportal.utils.Constants.COL_CLASS_SUBJECT + " TEXT");
            }
        } catch (Exception ignored) {}
        try {
            if (!tableExists(db, "class_lecturers")) {
                db.execSQL("CREATE TABLE IF NOT EXISTS class_lecturers (id INTEGER PRIMARY KEY AUTOINCREMENT, class_id INTEGER, lecturer_id INTEGER)");
            }
        } catch (Exception ignored) {}
        try {
            if (!tableExists(db, "class_enrollments")) {
                db.execSQL("CREATE TABLE IF NOT EXISTS class_enrollments (id INTEGER PRIMARY KEY AUTOINCREMENT, class_id INTEGER, student_id INTEGER)");
            }
        } catch (Exception ignored) {}
        // ensure timetable has week columns when upgrading
        try {
            final String tt = vn.fpt.academicportal.utils.Constants.TABLE_TIMETABLE;
            if (!tableExists(db, tt)) {
                db.execSQL("CREATE TABLE " + tt + " (" +
                        vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_CLASS_ID + " INTEGER, " +
                        vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_DAY + " INTEGER, " +
                        vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START + " INTEGER, " +
                        vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_END + " INTEGER, " +
                        vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ROOM + " TEXT, " +
                        vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_START + " INTEGER, " +
                        vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_END + " INTEGER, " +
                        vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START_DATE + " INTEGER" +
                        ")");
            } else {
                if (!columnExists(db, tt, vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_START)) {
                    db.execSQL("ALTER TABLE " + tt + " ADD COLUMN " + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_START + " INTEGER");
                }
                if (!columnExists(db, tt, vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_END)) {
                    db.execSQL("ALTER TABLE " + tt + " ADD COLUMN " + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_END + " INTEGER");
                }
                if (!columnExists(db, tt, vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START_DATE)) {
                    db.execSQL("ALTER TABLE " + tt + " ADD COLUMN " + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START_DATE + " INTEGER");
                }
            }
        } catch (Exception ignored) {}
        
        // ensure attendance has class_date column when upgrading
        try {
            final String at = vn.fpt.academicportal.utils.Constants.TABLE_ATTENDANCE;
            if (tableExists(db, at)) {
                if (!columnExists(db, at, vn.fpt.academicportal.utils.Constants.COL_ATT_CLASS_DATE)) {
                    db.execSQL("ALTER TABLE " + at + " ADD COLUMN " + vn.fpt.academicportal.utils.Constants.COL_ATT_CLASS_DATE + " INTEGER");
                }
            }
        } catch (Exception ignored) {}
    }

    // Check if a column exists in a table
    private boolean columnExists(SQLiteDatabase db, String tableName, String columnName) {
        Cursor c = null;
        try {
            c = db.rawQuery("PRAGMA table_info(" + tableName + ")", null);
            if (c != null) {
                while (c.moveToNext()) {
                    String col = c.getString(c.getColumnIndexOrThrow("name"));
                    if (columnName.equals(col)) return true;
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (c != null) c.close();
        }
        return false;
    }

    // Add missing user columns (safe no-op if column already exists)
    private void ensureUserColumns(SQLiteDatabase db) {
        final String table = vn.fpt.academicportal.utils.Constants.TABLE_USERS;
        try {
            if (!columnExists(db, table, vn.fpt.academicportal.utils.Constants.COL_USER_HE)) {
                // Can't add UNIQUE via ALTER TABLE easily; add the column without constraint to avoid crash
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + vn.fpt.academicportal.utils.Constants.COL_USER_HE + " TEXT");
            }
        } catch (Exception ignored) {
        }
        try {
            if (!columnExists(db, table, vn.fpt.academicportal.utils.Constants.COL_USER_PHONE)) {
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + vn.fpt.academicportal.utils.Constants.COL_USER_PHONE + " TEXT");
            }
        } catch (Exception ignored) {
        }
        try {
            if (!columnExists(db, table, vn.fpt.academicportal.utils.Constants.COL_USER_DEPARTMENT)) {
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + vn.fpt.academicportal.utils.Constants.COL_USER_DEPARTMENT + " TEXT");
            }
        } catch (Exception ignored) {
        }
    }

    private void ensureDefaultAdmin(SQLiteDatabase db) {
        // default admin: email "admin@fpt.edu", password "admin", role "ADMIN"
        Cursor c = db.query(vn.fpt.academicportal.utils.Constants.TABLE_USERS, null, vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + "=?",
                new String[]{"admin@fpt.edu"}, null, null, null);
        boolean exists = c != null && c.getCount() > 0;
        if (c != null) c.close();
        if (!exists) {
            ContentValues cv = new ContentValues();
            cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL, "admin@fpt.edu");
            cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_HE, "HEADMIN");
            cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_NAME, "Administrator");
            cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_ROLE, "ADMIN");
            cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_STATUS, 1);
            cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_PASSWORD, "admin");
            cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_PHONE, (String) null);
            cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_DEPARTMENT, (String) null);
            db.insert(vn.fpt.academicportal.utils.Constants.TABLE_USERS, null, cv);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        android.util.Log.d("DatabaseHelper", "onUpgrade called: oldVersion=" + oldVersion + ", newVersion=" + newVersion);
        
        try {
            db.execSQL("DROP TABLE IF EXISTS " + vn.fpt.academicportal.utils.Constants.TABLE_ATTENDANCE);
            db.execSQL("DROP TABLE IF EXISTS " + vn.fpt.academicportal.utils.Constants.TABLE_TIMETABLE);
            db.execSQL("DROP TABLE IF EXISTS " + vn.fpt.academicportal.utils.Constants.TABLE_CLASSES);
            db.execSQL("DROP TABLE IF EXISTS " + vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS);
            db.execSQL("DROP TABLE IF EXISTS " + vn.fpt.academicportal.utils.Constants.TABLE_USERS);
            db.execSQL("DROP TABLE IF EXISTS class_enrollments");
            db.execSQL("DROP TABLE IF EXISTS class_lecturers");
            android.util.Log.d("DatabaseHelper", "All tables dropped successfully");
            
            onCreate(db);
            android.util.Log.d("DatabaseHelper", "onCreate completed successfully");
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error during onUpgrade: " + e.getMessage(), e);
            throw e;
        }
    }

    // Example helper: insert user
    public long insertUser(String email, String name, String role) {
        return insertUserWithPassword(email, name, role, null, null, null, 1);
    }

    // Updated to include heCode, phone and status. Returns row id or -1 on conflict/failure.
    public long insertUserWithPassword(String email, String name, String role, String password, String heCode, String phone, int status) {
        if (email == null) return -1;
        // check duplicate email or he
        if (isEmailOrHeExists(email, heCode)) return -1;
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL, email);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_HE, heCode);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_NAME, name);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_ROLE, role);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_STATUS, status);
        if (password != null) cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_PASSWORD, password);
        if (phone != null) cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_PHONE, phone);
        long res = db.insertWithOnConflict(vn.fpt.academicportal.utils.Constants.TABLE_USERS, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        return res;
    }

    // Insert a lecturer with optional department, status and password. Returns row id or -1 on error/duplicate.
    public long insertLecturer(String email, String name, String department, int status, String password) {
        if (email == null) return -1;
        // ensure email unique
        if (isEmailOrHeExists(email, null)) return -1;
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL, email);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_NAME, name);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_ROLE, "LECTURER");
        cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_STATUS, status);
        if (department != null) cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_DEPARTMENT, department);
        if (password != null && !password.isEmpty()) {
            cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_PASSWORD, password);
        }
        long res = db.insertWithOnConflict(vn.fpt.academicportal.utils.Constants.TABLE_USERS, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        return res;
    }

    /**
     * Authenticate user by email and password. Returns User model if success, otherwise null.
     */
    public vn.fpt.academicportal.models.User authenticateUser(String email, String password) {
        Cursor c = getUserByEmail(email);
        if (c == null) return null;
        try {
            if (c.moveToFirst()) {
                String stored = c.getString(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_PASSWORD));
                if (stored != null && stored.equals(password)) {
                    long id = c.getLong(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_ID));
                    String name = c.getString(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_NAME));
                    String role = c.getString(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_ROLE));
                    int status = c.getInt(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_STATUS));
                    return new vn.fpt.academicportal.models.User(id, email, name, role, status);
                }
            }
        } finally {
            c.close();
        }
        return null;
    }

    public Cursor getUserByEmail(String email) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(vn.fpt.academicportal.utils.Constants.TABLE_USERS, null, vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + "=?", new String[]{email}, null, null, null);
    }
    
    /**
     * Update user password. Returns true if successful.
     */
    public boolean updatePassword(String email, String oldPassword, String newPassword) {
        if (email == null || email.isEmpty() || oldPassword == null || newPassword == null) {
            return false;
        }
        
        // Verify old password first
        vn.fpt.academicportal.models.User user = authenticateUser(email, oldPassword);
        if (user == null) {
            return false; // Old password incorrect
        }
        
        // Update password
        SQLiteDatabase db = getWritableDatabase();
        android.content.ContentValues cv = new android.content.ContentValues();
        cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_PASSWORD, newPassword);
        int rows = db.update(vn.fpt.academicportal.utils.Constants.TABLE_USERS, 
                            cv, 
                            vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + "=?", 
                            new String[]{email});
        return rows > 0;
    }

    /**
     * Update user profile information. Returns true if successful.
     */
    public boolean updateProfile(String email, String name, String phone, String department) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        
        SQLiteDatabase db = getWritableDatabase();
        android.content.ContentValues cv = new android.content.ContentValues();
        
        if (name != null) {
            cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_NAME, name);
        }
        if (phone != null) {
            cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_PHONE, phone.isEmpty() ? null : phone);
        }
        if (department != null) {
            cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_DEPARTMENT, department.isEmpty() ? null : department);
        }
        
        if (cv.size() == 0) {
            return false; // Nothing to update
        }
        
        int rows = db.update(vn.fpt.academicportal.utils.Constants.TABLE_USERS, 
                            cv, 
                            vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + "=?", 
                            new String[]{email});
        return rows > 0;
    }

    // New helper: check duplicate email or HE code
    public boolean isEmailOrHeExists(String email, String heCode) {
        SQLiteDatabase db = getReadableDatabase();
        String selection;
        String[] args;
        boolean heColumnPresent = columnExists(db, vn.fpt.academicportal.utils.Constants.TABLE_USERS, vn.fpt.academicportal.utils.Constants.COL_USER_HE);
        if (heCode != null && !heCode.isEmpty() && heColumnPresent) {
            selection = vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + "=? OR " + vn.fpt.academicportal.utils.Constants.COL_USER_HE + "=?";
            args = new String[]{email, heCode};
        } else {
            // fallback to only email if he_code column is missing or heCode not provided
            selection = vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + "=?";
            args = new String[]{email};
        }
        Cursor c = null;
        try {
            c = db.query(vn.fpt.academicportal.utils.Constants.TABLE_USERS, null, selection, args, null, null, null);
            boolean exists = c != null && c.getCount() > 0;
            return exists;
        } catch (Exception ex) {
            // If something went wrong (e.g., column missing), fallback to safe email-only check
            if (c != null) c.close();
            Cursor c2 = db.query(vn.fpt.academicportal.utils.Constants.TABLE_USERS, null, vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + "=?", new String[]{email}, null, null, null);
            boolean exists = c2 != null && c2.getCount() > 0;
            if (c2 != null) c2.close();
            return exists;
        } finally {
            if (c != null) c.close();
        }
    }

    // Insert a subject if code unique and credit > 0. Returns row id or -1 on error.
    public long insertSubject(String code, String name, int credit) {
        if (code == null || code.trim().isEmpty()) return -1;
        if (credit <= 0) return -1;
        SQLiteDatabase db = getWritableDatabase();
        // check duplicate code
        Cursor c = db.query(vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS, null, vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE + "=?", new String[]{code}, null, null, null);
        boolean exists = c != null && c.getCount() > 0;
        if (c != null) c.close();
        if (exists) return -1;
        ContentValues cv = new ContentValues();
        cv.put(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE, code);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_NAME, name);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CREDIT, credit);
        return db.insertWithOnConflict(vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    // Returns true if there exists any class referencing the subject code
    public boolean subjectHasClasses(String subjectCode) {
        if (subjectCode == null) return false;
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(vn.fpt.academicportal.utils.Constants.TABLE_CLASSES, null,
                vn.fpt.academicportal.utils.Constants.COL_CLASS_SUBJECT + "=?",
                new String[]{subjectCode}, null, null, null);
        boolean has = c != null && c.getCount() > 0;
        if (c != null) c.close();
        return has;
    }

    // Update subject by code (code is primary key-ish). Returns number of rows updated.
    public int updateSubject(String code, String name, int credit) {
        if (code == null) return 0;
        if (credit <= 0) return 0;
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_NAME, name);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CREDIT, credit);
        return db.update(vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS, cv, vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE + "=?", new String[]{code});
    }

    // Delete subject by code. Returns rows deleted (0 if none or if subject has classes).
    public int deleteSubject(String code) {
        if (code == null) return 0;
        // don't delete if there are classes
        if (subjectHasClasses(code)) return 0;
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS, vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE + "=?", new String[]{code});
    }

    // Insert class section: unique class code within semester and capacity bounds. Returns row id or -1.
    public long insertClassSection(String classCode, String subjectCode, String semester, int capacity) {
        if (classCode == null || classCode.trim().isEmpty()) return -1;
        if (subjectCode == null || subjectCode.trim().isEmpty()) return -1;
        if (semester == null || semester.trim().isEmpty()) return -1;
        if (capacity < vn.fpt.academicportal.utils.Constants.CLASS_MIN_CAPACITY || capacity > vn.fpt.academicportal.utils.Constants.CLASS_MAX_CAPACITY) return -1;
        SQLiteDatabase db = getWritableDatabase();
        // check uniqueness of classCode for given semester
        Cursor c = db.query(vn.fpt.academicportal.utils.Constants.TABLE_CLASSES, null, vn.fpt.academicportal.utils.Constants.COL_CLASS_CODE + "=? AND " + vn.fpt.academicportal.utils.Constants.COL_CLASS_SEMESTER + "=?", new String[]{classCode, semester}, null, null, null);
        boolean exists = c != null && c.getCount() > 0;
        if (c != null) c.close();
        if (exists) return -1;
        ContentValues cv = new ContentValues();
        cv.put(vn.fpt.academicportal.utils.Constants.COL_CLASS_CODE, classCode);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_CLASS_SUBJECT, subjectCode);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_CLASS_SEMESTER, semester);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_CLASS_CAPACITY, capacity);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_CLASS_STATUS, "OPEN");
        return db.insertWithOnConflict(vn.fpt.academicportal.utils.Constants.TABLE_CLASSES, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    // Update class section by id: validates uniqueness of class_code within semester (excluding the same id) and capacity bounds.
    public int updateClassSection(long id, String classCode, String subjectCode, String semester, int capacity) {
        if (id <= 0) return 0;
        if (classCode == null || classCode.trim().isEmpty()) return 0;
        if (subjectCode == null || subjectCode.trim().isEmpty()) return 0;
        if (semester == null || semester.trim().isEmpty()) return 0;
        if (capacity < vn.fpt.academicportal.utils.Constants.CLASS_MIN_CAPACITY || capacity > vn.fpt.academicportal.utils.Constants.CLASS_MAX_CAPACITY) return 0;

        SQLiteDatabase db = getWritableDatabase();
        // ensure uniqueness of classCode within semester excluding this id
        Cursor c = db.query(vn.fpt.academicportal.utils.Constants.TABLE_CLASSES, null,
                vn.fpt.academicportal.utils.Constants.COL_CLASS_CODE + "=? AND " + vn.fpt.academicportal.utils.Constants.COL_CLASS_SEMESTER + "=? AND " + vn.fpt.academicportal.utils.Constants.COL_CLASS_ID + "!=?",
                new String[]{classCode, semester, String.valueOf(id)}, null, null, null);
        boolean exists = c != null && c.getCount() > 0;
        if (c != null) c.close();
        if (exists) return 0;

        ContentValues cv = new ContentValues();
        cv.put(vn.fpt.academicportal.utils.Constants.COL_CLASS_CODE, classCode);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_CLASS_SUBJECT, subjectCode);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_CLASS_SEMESTER, semester);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_CLASS_CAPACITY, capacity);
        return db.update(vn.fpt.academicportal.utils.Constants.TABLE_CLASSES, cv, vn.fpt.academicportal.utils.Constants.COL_CLASS_ID + "=?", new String[]{String.valueOf(id)});
    }

    // Delete class by id. Returns number deleted. Prevent deletion if timetable entries exist for this class.
    public int deleteClassSection(long id) {
        if (id <= 0) return 0;
        SQLiteDatabase db = getWritableDatabase();
        // check timetable references
        Cursor c = db.query(vn.fpt.academicportal.utils.Constants.TABLE_TIMETABLE, null,
                vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_CLASS_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        boolean hasTimetable = c != null && c.getCount() > 0;
        if (c != null) c.close();
        if (hasTimetable) return 0;
        // safe to delete
        return db.delete(vn.fpt.academicportal.utils.Constants.TABLE_CLASSES, vn.fpt.academicportal.utils.Constants.COL_CLASS_ID + "=?", new String[]{String.valueOf(id)});
    }

    // Seed sample data for development/testing (subjects, lecturers, students, classes)
    public void seedSampleData() {
        SQLiteDatabase db = getWritableDatabase();
        // if subjects exist already, do nothing
        Cursor sc = db.query(vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS, null, null, null, null, null, null);
        boolean hasSubjects = sc != null && sc.getCount() > 0;
        if (sc != null) sc.close();
        if (hasSubjects) return;

        // Subjects
        insertSubject("PRJ301", "Project", 3);
        insertSubject("INT201", "Internet Technologies", 3);
        insertSubject("MTH101", "Calculus I", 4);
        insertSubject("PHY101", "Physics I", 3);
        insertSubject("ENG101", "English", 2);
        insertSubject("DBS200", "Databases", 3);
        insertSubject("OS210", "Operating Systems", 3);
        insertSubject("SE400", "Software Engineering", 3);

        // Lecturers
        insertLecturer("alice@fpt.edu", "Alice Nguyen", "Computer Science", 1, "alice123");
        insertLecturer("bob@fpt.edu", "Bob Tran", "Information Systems", 1, "bob123");

        // Students (few examples)
        insertUserWithPassword("s1@fpt.edu", "Student One", "STUDENT", "pass1", "HE1001", "0900000001",1);
        insertUserWithPassword("s2@fpt.edu", "Student Two", "STUDENT", "pass2", "HE1002", "0900000002",1);
        insertUserWithPassword("s3@fpt.edu", "Student Three", "STUDENT", "pass3", "HE1003", "0900000003",1);

        // Classes (class code unique per semester)
        insertClassSection("PRJ301-G1", "PRJ301", "FALL2025", 30);
        insertClassSection("PRJ301-G2", "PRJ301", "FALL2025", 35);
        insertClassSection("DBS200-G1", "DBS200", "FALL2025", 40);
    }

    // Add N additional subjects programmatically (codes AUTO001..). Returns number inserted.
    public int seedAdditionalSubjects(int n) {
        if (n <= 0) return 0;
        int inserted = 0;
        for (int i = 1; i <= n; i++) {
            String code = String.format("AUTO%03d", i);
            // ensure code unique by adding suffix if needed
            String tryCode = code;
            int suffix = 0;
            while (isSubjectCodeExists(tryCode)) {
                suffix++;
                tryCode = code + "_" + suffix;
            }
            String name = "Auto Subject " + tryCode;
            int credit = 2 + (i % 3); // 2..4
            long id = insertSubject(tryCode, name, credit);
            if (id > 0) inserted++;
        }
        return inserted;
    }

    // Helper: check if subject code exists
    private boolean isSubjectCodeExists(String code) {
        if (code == null) return false;
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS, null, vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE + "=?", new String[]{code}, null, null, null);
        boolean exists = c != null && c.getCount() > 0;
        if (c != null) c.close();
        return exists;
    }

    // Remove seeded data inserted by seedSampleData/seedAdditionalSubjects
    // Deletes classes referencing these subjects OR with class_code like 'AUTO%'
    // Deletes subjects (including AUTO%).
    // Deletes sample users added by seedSampleData.
    // Returns the total number of rows deleted (approximate: classes+subjects+users).
    public int clearSeedData() {
        SQLiteDatabase db = getWritableDatabase();
        int total = 0;
        db.beginTransaction();
        try {
            // Known sample subject codes from seedSampleData
            String[] sampleSubjects = new String[]{"PRJ301", "INT201", "MTH101", "PHY101", "ENG101", "DBS200", "OS210", "SE400"};

            // Delete classes referencing these subjects OR with class_code like 'AUTO%'
            StringBuilder classWhere = new StringBuilder();
            List<String> classArgs = new ArrayList<>();
            if (sampleSubjects.length>0) {
                classWhere.append(vn.fpt.academicportal.utils.Constants.COL_CLASS_SUBJECT + " IN (");
                for (int i=0;i<sampleSubjects.length;i++){
                    if (i>0) classWhere.append(",");
                    classWhere.append("?");
                    classArgs.add(sampleSubjects[i]);
                }
                classWhere.append(")");
            }
            if (classWhere.length()>0) {
                classWhere.append(" OR ").append(vn.fpt.academicportal.utils.Constants.COL_CLASS_CODE + " LIKE ?");
                classArgs.add("AUTO%");
            } else {
                classWhere.append(vn.fpt.academicportal.utils.Constants.COL_CLASS_CODE + " LIKE ?");
                classArgs.add("AUTO%");
            }
            int delClasses = db.delete(vn.fpt.academicportal.utils.Constants.TABLE_CLASSES, classWhere.toString(), classArgs.toArray(new String[0]));
            total += delClasses;

            // Delete subjects: specific sample list and AUTO% pattern
            StringBuilder subjWhere = new StringBuilder();
            List<String> subjArgs = new ArrayList<>();
            subjWhere.append(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE + " IN (");
            for (int i=0;i<sampleSubjects.length;i++){
                if (i>0) subjWhere.append(",");
                subjWhere.append("?");
                subjArgs.add(sampleSubjects[i]);
            }
            subjWhere.append(") OR ").append(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE + " LIKE ?");
            subjArgs.add("AUTO%");
            int delSubjects = db.delete(vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS, subjWhere.toString(), subjArgs.toArray(new String[0]));
            total += delSubjects;

            // Delete sample users by email list and students with s%@fpt.edu pattern
            String[] sampleEmails = new String[]{"alice@fpt.edu", "bob@fpt.edu", "s1@fpt.edu", "s2@fpt.edu", "s3@fpt.edu"};
            StringBuilder userWhere = new StringBuilder();
            List<String> userArgs = new ArrayList<>();
            userWhere.append(vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + " IN (");
            for (int i=0;i<sampleEmails.length;i++){
                if (i>0) userWhere.append(",");
                userWhere.append("?");
                userArgs.add(sampleEmails[i]);
            }
            userWhere.append(") OR " + vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + " LIKE ?");
            userArgs.add("s%@fpt.edu");

            int delUsers = db.delete(vn.fpt.academicportal.utils.Constants.TABLE_USERS, userWhere.toString(), userArgs.toArray(new String[0]));
            total += delUsers;

            db.setTransactionSuccessful();
        } catch (Exception ex) {
            // best-effort
        } finally {
            db.endTransaction();
        }
        return total;
    }

    // Return cursor of all lecturers (users.role='LECTURER')
    public Cursor getAllLecturers() {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(vn.fpt.academicportal.utils.Constants.TABLE_USERS, null, vn.fpt.academicportal.utils.Constants.COL_USER_ROLE + "=?", new String[]{"LECTURER"}, null, null, vn.fpt.academicportal.utils.Constants.COL_USER_NAME + " ASC");
    }

    // Get assigned lecturers for a class as list of user ids
    public List<Long> getAssignedLecturerIds(long classId) {
        List<Long> res = new ArrayList<>();
        if (classId <= 0) return res;
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query("class_lecturers", null, "class_id=?", new String[]{String.valueOf(classId)}, null, null, null);
        if (c != null) {
            while (c.moveToNext()) {
                long lid = c.getLong(c.getColumnIndexOrThrow("lecturer_id"));
                res.add(lid);
            }
            c.close();
        }
        return res;
    }

    // Get assigned lecturers' display names for a class (comma separated)
    public String getAssignedLecturerNames(long classId) {
        if (classId <= 0) return null;
        try {
            List<Long> ids = getAssignedLecturerIds(classId);
            if (ids == null || ids.isEmpty()) return null;
            SQLiteDatabase db = getReadableDatabase();
            StringBuilder sb = new StringBuilder();
            for (Long id : ids) {
                if (id == null || id <= 0) continue;
                try {
                    Cursor c = db.query(vn.fpt.academicportal.utils.Constants.TABLE_USERS, null, vn.fpt.academicportal.utils.Constants.COL_USER_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
                    if (c != null) {
                        try {
                            if (c.moveToFirst()) {
                                try {
                                    int nameIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_NAME);
                                    if (!c.isNull(nameIndex)) {
                                        String name = c.getString(nameIndex);
                                        if (name != null && !name.isEmpty()) {
                                            if (sb.length() > 0) sb.append(", ");
                                            sb.append(name);
                                        }
                                    }
                                } catch (Exception e) {
                                    android.util.Log.w("DatabaseHelper", "Error getting lecturer name: " + e.getMessage());
                                }
                            }
                        } finally {
                            c.close();
                        }
                    }
                } catch (Exception e) {
                    android.util.Log.w("DatabaseHelper", "Error querying lecturer: " + e.getMessage());
                }
            }
            return sb.length() > 0 ? sb.toString() : null;
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error getting assigned lecturer names: " + e.getMessage());
            return null;
        }
    }

    // Assign lecturer to class (simple insert). Returns row id or -1.
    public long assignLecturerToClass(long classId, long lecturerId) {
        if (classId <= 0 || lecturerId <= 0) {
            android.util.Log.w("DatabaseHelper", "Invalid parameters - classId: " + classId + ", lecturerId: " + lecturerId);
            return -1;
        }
        try {
            // avoid duplicate
            SQLiteDatabase db = getReadableDatabase();
            Cursor c = db.query("class_lecturers", null, "class_id=? AND lecturer_id=?", new String[]{String.valueOf(classId), String.valueOf(lecturerId)}, null, null, null);
            boolean exists = c != null && c.getCount() > 0;
            if (c != null) c.close();
            if (exists) {
                android.util.Log.d("DatabaseHelper", "Assignment already exists - classId: " + classId + ", lecturerId: " + lecturerId);
                return 1; // Return 1 to indicate success (already assigned)
            }
            SQLiteDatabase wdb = getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("class_id", classId);
            cv.put("lecturer_id", lecturerId);
            long result = wdb.insertWithOnConflict("class_lecturers", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
            if (result > 0) {
                android.util.Log.d("DatabaseHelper", "Successfully assigned lecturer " + lecturerId + " to class " + classId + ", rowId: " + result);
            } else {
                android.util.Log.w("DatabaseHelper", "Failed to assign lecturer " + lecturerId + " to class " + classId + " (maybe duplicate or constraint violation)");
            }
            return result;
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error assigning lecturer to class: " + e.getMessage(), e);
            return -1;
        }
    }

    // Remove assignment
    public int unassignLecturerFromClass(long classId, long lecturerId) {
        if (classId <= 0 || lecturerId <= 0) return 0;
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("class_lecturers", "class_id=? AND lecturer_id=?", new String[]{String.valueOf(classId), String.valueOf(lecturerId)});
    }

    // Get class enrollment info (student count, capacity)
    public Cursor getClassEnrollmentInfo(long classId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query("class_enrollments", null, "class_id=?", new String[]{String.valueOf(classId)}, null, null, null);
    }

    // Return cursor of timetable entries for a class
    public Cursor getTimetableForClass(long classId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(vn.fpt.academicportal.utils.Constants.TABLE_TIMETABLE, null, vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_CLASS_ID + "=?", new String[]{String.valueOf(classId)}, null, null, vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_DAY + "," + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START + " ASC");
    }

    // Insert timetable entry after validating room and lecturer conflicts. Returns row id or -1.
    public long insertTimetableEntry(long classId, int day, int startTime, int endTime, String room, Integer weekStart, Integer weekEnd, Long startDate) {
        if (classId <= 0 || day < 0 || startTime < 0 || endTime <= startTime || room == null || room.trim().isEmpty()) return -1;
        if (weekStart == null) weekStart = 1; if (weekEnd == null) weekEnd = weekStart;
        SQLiteDatabase db = getWritableDatabase();
        // Check room conflict: existing entry with same room and day where times overlap and weeks overlap
        String roomWhere = vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ROOM + "=? AND " + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_DAY + "=? AND NOT(" + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_END + "<=? OR " + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START + ">=? ) AND NOT(" + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_END + "<? OR " + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_START + ">? )";
        Cursor rc = db.query(vn.fpt.academicportal.utils.Constants.TABLE_TIMETABLE, null, roomWhere, new String[]{room, String.valueOf(day), String.valueOf(startTime), String.valueOf(endTime), String.valueOf(weekStart), String.valueOf(weekEnd)}, null, null, null);
        boolean roomConflict = rc != null && rc.getCount() > 0;
        if (rc != null) rc.close();
        if (roomConflict) return -1;

        // Check lecturer conflicts: for each lecturer assigned to this class, ensure they don't have other classes overlapping
        Cursor lc = db.query("class_lecturers", null, "class_id=?", new String[]{String.valueOf(classId)}, null, null, null);
        List<Long> lecturerIds = new ArrayList<>();
        if (lc != null) {
            while (lc.moveToNext()) {
                long lid = lc.getLong(lc.getColumnIndexOrThrow("lecturer_id"));
                lecturerIds.add(lid);
            }
            lc.close();
        }
        for (Long lid : lecturerIds) {
            // classes this lecturer teaches
            Cursor cl = db.query("class_lecturers", null, "lecturer_id=?", new String[]{String.valueOf(lid)}, null, null, null);
            if (cl != null) {
                while (cl.moveToNext()) {
                    long otherClassId = cl.getLong(cl.getColumnIndexOrThrow("class_id"));
                    if (otherClassId == classId) continue;
                    Cursor oc = db.query(vn.fpt.academicportal.utils.Constants.TABLE_TIMETABLE, null, vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_CLASS_ID + "=? AND " + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_DAY + "=?", new String[]{String.valueOf(otherClassId), String.valueOf(day)}, null, null, null);
                    if (oc != null) {
                        while (oc.moveToNext()) {
                            int ostart = oc.getInt(oc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START));
                            int oend = oc.getInt(oc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_END));
                            int owStart = 1; int owEnd = 1;
                            try { owStart = oc.getInt(oc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_START)); } catch (Exception ignored) {}
                            try { owEnd = oc.getInt(oc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_END)); } catch (Exception ignored) {}
                            boolean timeOverlap = !(oend <= startTime || endTime <= ostart);
                            boolean weekOverlap = !(owEnd < weekStart || weekEnd < owStart);
                            if (timeOverlap && weekOverlap) {
                                oc.close(); cl.close();
                                return -1;
                            }
                        }
                        oc.close();
                    }
                }
                cl.close();
            }
        }

        ContentValues cv = new ContentValues();
        cv.put(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_CLASS_ID, classId);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_DAY, day);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START, startTime);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_END, endTime);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ROOM, room);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_START, weekStart);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_END, weekEnd);
        if (startDate != null) {
            cv.put(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START_DATE, startDate);
        }
        return db.insertWithOnConflict(vn.fpt.academicportal.utils.Constants.TABLE_TIMETABLE, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    // Delete timetable entry
    public int deleteTimetableEntry(long timetableId) {
        if (timetableId <= 0) return 0;
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(vn.fpt.academicportal.utils.Constants.TABLE_TIMETABLE, vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ID + "=?", new String[]{String.valueOf(timetableId)});
    }

    // Calculate class dates from timetable entry
    // Returns list of dates (timestamps) for classes based on start_date, week_start, week_end, and day
    public java.util.List<Long> calculateClassDates(long timetableId) {
        java.util.List<Long> dates = new java.util.ArrayList<>();
        if (timetableId <= 0) return dates;
        
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(vn.fpt.academicportal.utils.Constants.TABLE_TIMETABLE, null, 
                vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ID + "=?", 
                new String[]{String.valueOf(timetableId)}, null, null, null);
        
        if (c != null && c.moveToFirst()) {
            try {
                int dayIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_DAY);
                int weekStartIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_START);
                int weekEndIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_END);
                int startDateIndex = c.getColumnIndex(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START_DATE);
                
                int day = c.getInt(dayIndex);
                int weekStart = c.getInt(weekStartIndex);
                int weekEnd = c.getInt(weekEndIndex);
                long startDate = 0;
                
                if (startDateIndex >= 0 && !c.isNull(startDateIndex)) {
                    startDate = c.getLong(startDateIndex);
                }
                
                if (startDate > 0) {
                    // startDate is already the first class date (calculated when inserting)
                    // Just add 7 days for each subsequent week
                    for (int week = weekStart; week <= weekEnd; week++) {
                        if (week == weekStart) {
                            dates.add(startDate);
                        } else {
                            long weekDate = startDate + ((week - weekStart) * 7L * 24L * 60L * 60L * 1000L);
                            dates.add(weekDate);
                        }
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("DatabaseHelper", "Error calculating class dates: " + e.getMessage(), e);
            } finally {
                c.close();
            }
        } else {
            if (c != null) c.close();
        }
        
        return dates;
    }

    // Return cursor of all students (users.role='STUDENT')
    public Cursor getAllStudents() {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(vn.fpt.academicportal.utils.Constants.TABLE_USERS, null, vn.fpt.academicportal.utils.Constants.COL_USER_ROLE + "=?", new String[]{"STUDENT"}, null, null, vn.fpt.academicportal.utils.Constants.COL_USER_NAME + " ASC");
    }

    // Check if a student is already enrolled in a class
    public boolean isStudentEnrolled(long classId, long studentId) {
        if (classId <= 0 || studentId <= 0) return false;
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query("class_enrollments", null, "class_id=? AND student_id=?", new String[]{String.valueOf(classId), String.valueOf(studentId)}, null, null, null);
        boolean enrolled = c != null && c.getCount() > 0;
        if (c != null) c.close();
        return enrolled;
    }

    // Get current enrollment count for a class
    public int getEnrollmentCount(long classId) {
        if (classId <= 0) return 0;
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query("class_enrollments", null, "class_id=?", new String[]{String.valueOf(classId)}, null, null, null);
        int cnt = 0;
        if (c != null) {
            cnt = c.getCount();
            c.close();
        }
        return cnt;
    }

    // Enroll a student in a class if capacity allows and not already enrolled. Returns row id or -1 on failure.
    public long enrollStudent(long classId, long studentId) {
        if (classId <= 0 || studentId <= 0) return -1;
        // check already enrolled
        if (isStudentEnrolled(classId, studentId)) return -1;
        // check class capacity
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(vn.fpt.academicportal.utils.Constants.TABLE_CLASSES, null, vn.fpt.academicportal.utils.Constants.COL_CLASS_ID + "=?", new String[]{String.valueOf(classId)}, null, null, null);
        int capacity = 0;
        if (c != null && c.moveToFirst()) {
            try { capacity = c.getInt(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_CLASS_CAPACITY)); } catch (Exception ignored) {}
        }
        if (c != null) c.close();
        int enrolled = getEnrollmentCount(classId);
        if (capacity > 0 && enrolled >= capacity) return -1; // full

        SQLiteDatabase wdb = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("class_id", classId);
        cv.put("student_id", studentId);
        return wdb.insertWithOnConflict("class_enrollments", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    // Unenroll a student (remove mapping). Returns number of rows deleted.
    public int unenrollStudent(long classId, long studentId) {
        if (classId <= 0 || studentId <= 0) return 0;
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("class_enrollments", "class_id=? AND student_id=?", new String[]{String.valueOf(classId), String.valueOf(studentId)});
    }

    // Check if a student is enrolled in any classes
    public boolean hasStudentEnrollments(long studentId) {
        if (studentId <= 0) return false;
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM class_enrollments WHERE student_id=?", new String[]{String.valueOf(studentId)});
        boolean hasEnrollments = false;
        if (c != null && c.moveToFirst()) {
            hasEnrollments = c.getInt(0) > 0;
        }
        if (c != null) c.close();
        return hasEnrollments;
    }

    // Return cursor of timetable entries for a given student for a specific week number.
    // We find classes the student is enrolled in, then join to timetable entries where the week range includes the requested week.
    public Cursor getTimetableForStudentWeek(long studentId, int weekNumber) {
        if (studentId <= 0 || weekNumber < 0) return null;
        SQLiteDatabase db = getReadableDatabase();
        // select t.* from timetable t join class_enrollments e on t.class_id=e.class_id where e.student_id=? and (week_start<=? and week_end>=?)
        String sql = "SELECT t.* FROM " + vn.fpt.academicportal.utils.Constants.TABLE_TIMETABLE + " t JOIN class_enrollments e ON t." + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_CLASS_ID + "=e.class_id WHERE e.student_id=? AND ( (t." + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_START + " IS NULL OR t." + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_START + "<=?) AND (t." + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_END + " IS NULL OR t." + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_END + ">=? ) ) ORDER BY t." + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_DAY + ", t." + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START + " ASC";
        Cursor c = db.rawQuery(sql, new String[]{String.valueOf(studentId), String.valueOf(weekNumber), String.valueOf(weekNumber)});
        return c;
    }

    // Get class section basic info by id: returns Cursor with class row
    public Cursor getClassById(long classId) {
        if (classId <= 0) return null;
        SQLiteDatabase db = getReadableDatabase();
        return db.query(vn.fpt.academicportal.utils.Constants.TABLE_CLASSES, null, vn.fpt.academicportal.utils.Constants.COL_CLASS_ID + "=?", new String[]{String.valueOf(classId)}, null, null, null);
    }
    
    // Get all classes assigned to a lecturer
    public Cursor getClassesForLecturer(long lecturerId) {
        if (lecturerId <= 0) {
            android.util.Log.w("DatabaseHelper", "Invalid lecturerId: " + lecturerId);
            return null;
        }
        try {
            SQLiteDatabase db = getReadableDatabase();
            String sql = "SELECT DISTINCT c.* FROM " + vn.fpt.academicportal.utils.Constants.TABLE_CLASSES + " c " +
                        "JOIN class_lecturers cl ON c." + vn.fpt.academicportal.utils.Constants.COL_CLASS_ID + " = cl.class_id " +
                        "WHERE cl.lecturer_id = ? " +
                        "ORDER BY c." + vn.fpt.academicportal.utils.Constants.COL_CLASS_CODE + " ASC";
            android.util.Log.d("DatabaseHelper", "Querying classes for lecturer " + lecturerId + ": " + sql);
            Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(lecturerId)});
            
            // Debug: Check if class_lecturers table has data
            Cursor debugCursor = db.rawQuery("SELECT * FROM class_lecturers WHERE lecturer_id = ?", new String[]{String.valueOf(lecturerId)});
            if (debugCursor != null) {
                int count = debugCursor.getCount();
                android.util.Log.d("DatabaseHelper", "Found " + count + " assignments in class_lecturers for lecturer " + lecturerId);
                if (count > 0) {
                    while (debugCursor.moveToNext()) {
                        try {
                            long cid = debugCursor.getLong(debugCursor.getColumnIndexOrThrow("class_id"));
                            android.util.Log.d("DatabaseHelper", "Assignment: lecturer_id=" + lecturerId + ", class_id=" + cid);
                        } catch (Exception e) {
                            android.util.Log.e("DatabaseHelper", "Error reading assignment: " + e.getMessage());
                        }
                    }
                }
                debugCursor.close();
            }
            
            if (cursor != null) {
                int resultCount = cursor.getCount();
                android.util.Log.d("DatabaseHelper", "Query returned " + resultCount + " classes");
            }
            return cursor;
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error in getClassesForLecturer: " + e.getMessage(), e);
            return null;
        }
    }
    
    // Get all students enrolled in a class
    public Cursor getStudentsInClass(long classId) {
        if (classId <= 0) return null;
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT u.* FROM " + vn.fpt.academicportal.utils.Constants.TABLE_USERS + " u " +
                    "JOIN class_enrollments e ON u." + vn.fpt.academicportal.utils.Constants.COL_USER_ID + " = e.student_id " +
                    "WHERE e.class_id = ? AND u." + vn.fpt.academicportal.utils.Constants.COL_USER_ROLE + " = 'STUDENT' " +
                    "ORDER BY u." + vn.fpt.academicportal.utils.Constants.COL_USER_NAME + " ASC";
        return db.rawQuery(sql, new String[]{String.valueOf(classId)});
    }
    
    // Mark attendance for a student in a timetable entry
    public long markAttendance(long timetableId, long studentId, int status) {
        return markAttendance(timetableId, studentId, status, 0);
    }
    
    // Mark attendance for a student in a timetable entry with specific class date
    public long markAttendance(long timetableId, long studentId, int status, long classDate) {
        if (timetableId <= 0 || studentId <= 0) return -1;
        SQLiteDatabase db = getWritableDatabase();
        
        // Check if attendance already exists for this timetable, student, and date
        String whereClause = vn.fpt.academicportal.utils.Constants.COL_ATT_TIMETABLE_ID + "=? AND " +
                vn.fpt.academicportal.utils.Constants.COL_ATT_STUDENT_ID + "=?";
        String[] whereArgs;
        
        if (classDate > 0) {
            whereClause += " AND " + vn.fpt.academicportal.utils.Constants.COL_ATT_CLASS_DATE + "=?";
            whereArgs = new String[]{String.valueOf(timetableId), String.valueOf(studentId), String.valueOf(classDate)};
        } else {
            whereArgs = new String[]{String.valueOf(timetableId), String.valueOf(studentId)};
        }
        
        Cursor c = db.query(vn.fpt.academicportal.utils.Constants.TABLE_ATTENDANCE, null, whereClause, whereArgs, null, null, null);
        
        android.content.ContentValues cv = new android.content.ContentValues();
        cv.put(vn.fpt.academicportal.utils.Constants.COL_ATT_TIMETABLE_ID, timetableId);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_ATT_STUDENT_ID, studentId);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_ATT_STATUS, status);
        cv.put(vn.fpt.academicportal.utils.Constants.COL_ATT_TIMESTAMP, System.currentTimeMillis());
        if (classDate > 0) {
            cv.put(vn.fpt.academicportal.utils.Constants.COL_ATT_CLASS_DATE, classDate);
        }
        
        long result;
        if (c != null && c.getCount() > 0) {
            // Update existing
            result = db.update(vn.fpt.academicportal.utils.Constants.TABLE_ATTENDANCE, cv, whereClause, whereArgs) > 0 ? 1 : -1;
        } else {
            // Insert new
            result = db.insert(vn.fpt.academicportal.utils.Constants.TABLE_ATTENDANCE, null, cv);
        }
        if (c != null) c.close();
        return result;
    }
    
    // Get attendance for a timetable entry
    public Cursor getAttendanceForTimetable(long timetableId) {
        if (timetableId <= 0) return null;
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT a.*, u." + vn.fpt.academicportal.utils.Constants.COL_USER_NAME + ", u." + 
                    vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + ", u." + 
                    vn.fpt.academicportal.utils.Constants.COL_USER_HE + " " +
                    "FROM " + vn.fpt.academicportal.utils.Constants.TABLE_ATTENDANCE + " a " +
                    "JOIN " + vn.fpt.academicportal.utils.Constants.TABLE_USERS + " u ON a." +
                    vn.fpt.academicportal.utils.Constants.COL_ATT_STUDENT_ID + " = u." +
                    vn.fpt.academicportal.utils.Constants.COL_USER_ID + " " +
                    "WHERE a." + vn.fpt.academicportal.utils.Constants.COL_ATT_TIMETABLE_ID + " = ? " +
                    "ORDER BY u." + vn.fpt.academicportal.utils.Constants.COL_USER_NAME + " ASC";
        return db.rawQuery(sql, new String[]{String.valueOf(timetableId)});
    }
    
    public Cursor getAttendanceForTimetableAndDate(long timetableId, long classDate) {
        if (timetableId <= 0 || classDate <= 0) return null;
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT a.*, u." + vn.fpt.academicportal.utils.Constants.COL_USER_NAME + ", u." + 
                    vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + ", u." + 
                    vn.fpt.academicportal.utils.Constants.COL_USER_HE + " " +
                    "FROM " + vn.fpt.academicportal.utils.Constants.TABLE_ATTENDANCE + " a " +
                    "JOIN " + vn.fpt.academicportal.utils.Constants.TABLE_USERS + " u ON a." +
                    vn.fpt.academicportal.utils.Constants.COL_ATT_STUDENT_ID + " = u." +
                    vn.fpt.academicportal.utils.Constants.COL_USER_ID + " " +
                    "WHERE a." + vn.fpt.academicportal.utils.Constants.COL_ATT_TIMETABLE_ID + " = ? " +
                    "AND a." + vn.fpt.academicportal.utils.Constants.COL_ATT_CLASS_DATE + " = ? " +
                    "ORDER BY u." + vn.fpt.academicportal.utils.Constants.COL_USER_NAME + " ASC";
        return db.rawQuery(sql, new String[]{String.valueOf(timetableId), String.valueOf(classDate)});
    }
    
    public Cursor getClassesForStudent(long studentId) {
        if (studentId <= 0) return null;
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT DISTINCT c.* FROM " + vn.fpt.academicportal.utils.Constants.TABLE_CLASSES + " c " +
                    "JOIN class_enrollments e ON c." + vn.fpt.academicportal.utils.Constants.COL_CLASS_ID + " = e.class_id " +
                    "WHERE e.student_id = ? " +
                    "ORDER BY c." + vn.fpt.academicportal.utils.Constants.COL_CLASS_CODE + " ASC";
        return db.rawQuery(sql, new String[]{String.valueOf(studentId)});
    }
    
    public Cursor getStudentAttendanceForClass(long studentId, long classId) {
        if (studentId <= 0 || classId <= 0) return null;
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT a." + vn.fpt.academicportal.utils.Constants.COL_ATT_STATUS + ", " +
                    "a." + vn.fpt.academicportal.utils.Constants.COL_ATT_CLASS_DATE + " " +
                    "FROM " + vn.fpt.academicportal.utils.Constants.TABLE_ATTENDANCE + " a " +
                    "JOIN " + vn.fpt.academicportal.utils.Constants.TABLE_TIMETABLE + " t ON " +
                    "a." + vn.fpt.academicportal.utils.Constants.COL_ATT_TIMETABLE_ID + " = t." + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ID + " " +
                    "WHERE a." + vn.fpt.academicportal.utils.Constants.COL_ATT_STUDENT_ID + " = ? " +
                    "AND t." + vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_CLASS_ID + " = ? " +
                    "AND a." + vn.fpt.academicportal.utils.Constants.COL_ATT_CLASS_DATE + " IS NOT NULL " +
                    "ORDER BY a." + vn.fpt.academicportal.utils.Constants.COL_ATT_CLASS_DATE + " ASC";
        return db.rawQuery(sql, new String[]{String.valueOf(studentId), String.valueOf(classId)});
    }
}
