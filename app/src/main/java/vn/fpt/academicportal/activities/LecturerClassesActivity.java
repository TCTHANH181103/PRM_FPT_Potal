package vn.fpt.academicportal.activities;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import vn.fpt.academicportal.R;
import vn.fpt.academicportal.database.DatabaseHelper;
import vn.fpt.academicportal.utils.Constants;

public class LecturerClassesActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private RecyclerView rv;
    private TextView tvEmpty;
    private long lecturerId = -1;
    private ClassAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lecturer_classes);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Danh sách lớp");
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(android.R.drawable.ic_media_previous);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);
        rv = findViewById(R.id.rv_classes);
        tvEmpty = findViewById(R.id.tv_empty);

        if (rv == null) {
            android.util.Log.e("LecturerClasses", "RecyclerView is null!");
            return;
        }
        if (tvEmpty == null) {
            android.util.Log.e("LecturerClasses", "tvEmpty is null!");
        }

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        rv.setLayoutManager(layoutManager);
        adapter = new ClassAdapter();
        rv.setAdapter(adapter);
        rv.setHasFixedSize(false);
        rv.setVisibility(View.VISIBLE);
        
        android.util.Log.d("LecturerClasses", "RecyclerView initialized - LayoutManager: " + (rv.getLayoutManager() != null) + ", Adapter: " + (rv.getAdapter() != null) + ", Visibility: " + rv.getVisibility());

        // Get lecturer ID from email
        String email = getIntent() != null ? getIntent().getStringExtra("user_email") : null;
        android.util.Log.d("LecturerClasses", "Email from intent: " + email);
        
        if (email != null && !email.isEmpty()) {
            try {
                Cursor cu = db.getUserByEmail(email);
                if (cu != null) {
                    try {
                        if (cu.moveToFirst()) {
                            lecturerId = cu.getLong(cu.getColumnIndexOrThrow(Constants.COL_USER_ID));
                            String name = "";
                            String role = "";
                            try {
                                int nameIndex = cu.getColumnIndexOrThrow(Constants.COL_USER_NAME);
                                if (!cu.isNull(nameIndex)) {
                                    name = cu.getString(nameIndex);
                                }
                            } catch (Exception ignored) {}
                            try {
                                int roleIndex = cu.getColumnIndexOrThrow(Constants.COL_USER_ROLE);
                                if (!cu.isNull(roleIndex)) {
                                    role = cu.getString(roleIndex);
                                }
                            } catch (Exception ignored) {}
                            android.util.Log.d("LecturerClasses", "Found user - ID: " + lecturerId + ", Name: " + name + ", Role: " + role);
                        } else {
                            android.util.Log.e("LecturerClasses", "No user found with email: " + email);
                        }
                    } finally {
                        cu.close();
                    }
                } else {
                    android.util.Log.e("LecturerClasses", "Cursor is null for email: " + email);
                }
            } catch (Exception e) {
                android.util.Log.e("LecturerClasses", "Error getting user by email: " + e.getMessage(), e);
            }
        } else {
            android.util.Log.e("LecturerClasses", "Email is null or empty");
        }

        android.util.Log.d("LecturerClasses", "Lecturer ID before loadClasses: " + lecturerId);
        
        // Wait for layout to be measured before loading data
        if (rv != null) {
            rv.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    rv.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    android.util.Log.d("LecturerClasses", "Layout measured - RecyclerView width: " + rv.getWidth() + ", height: " + rv.getHeight());
                    loadClasses();
                }
            });
        } else {
            loadClasses();
        }
    }

    private void loadClasses() {
        android.util.Log.d("LecturerClasses", "loadClasses() called with lecturerId: " + lecturerId);
        
        if (lecturerId <= 0) {
            android.util.Log.w("LecturerClasses", "Invalid lecturerId: " + lecturerId);
            if (tvEmpty != null) {
                tvEmpty.setText("Không tìm thấy thông tin giảng viên");
                tvEmpty.setVisibility(View.VISIBLE);
            }
            if (rv != null) {
                rv.setVisibility(View.GONE);
            }
            return;
        }

        try {
            android.util.Log.d("LecturerClasses", "Querying classes for lecturer ID: " + lecturerId);
            Cursor c = db.getClassesForLecturer(lecturerId);
            List<ClassItem> items = new ArrayList<>();

            if (c != null) {
                try {
                    int count = c.getCount();
                    android.util.Log.d("LecturerClasses", "Found " + count + " classes for lecturer");
                    
                    while (c.moveToNext()) {
                        try {
                            long classId = c.getLong(c.getColumnIndexOrThrow(Constants.COL_CLASS_ID));
                            String classCode = "";
                            String subjectCode = "";
                            String semester = "";
                            int capacity = 0;
                            int enrolled = 0;

                            try {
                                int codeIndex = c.getColumnIndexOrThrow(Constants.COL_CLASS_CODE);
                                if (!c.isNull(codeIndex)) {
                                    classCode = c.getString(codeIndex);
                                }
                            } catch (Exception e) {
                                android.util.Log.e("LecturerClasses", "Error getting class code: " + e.getMessage());
                            }

                            try {
                                int subjIndex = c.getColumnIndexOrThrow(Constants.COL_CLASS_SUBJECT);
                                if (!c.isNull(subjIndex)) {
                                    subjectCode = c.getString(subjIndex);
                                }
                            } catch (Exception e) {
                                android.util.Log.e("LecturerClasses", "Error getting subject code: " + e.getMessage());
                            }

                            try {
                                int semIndex = c.getColumnIndexOrThrow(Constants.COL_CLASS_SEMESTER);
                                if (!c.isNull(semIndex)) {
                                    semester = c.getString(semIndex);
                                }
                            } catch (Exception e) {
                                android.util.Log.e("LecturerClasses", "Error getting semester: " + e.getMessage());
                            }

                            try {
                                int capIndex = c.getColumnIndexOrThrow(Constants.COL_CLASS_CAPACITY);
                                if (!c.isNull(capIndex)) {
                                    capacity = c.getInt(capIndex);
                                }
                            } catch (Exception e) {
                                android.util.Log.e("LecturerClasses", "Error getting capacity: " + e.getMessage());
                            }

                            try {
                                enrolled = db.getEnrollmentCount(classId);
                            } catch (Exception e) {
                                android.util.Log.w("LecturerClasses", "Error getting enrollment count: " + e.getMessage());
                            }

                            android.util.Log.d("LecturerClasses", "Parsed class: ID=" + classId + ", Code=" + classCode + ", Subject=" + subjectCode);
                            ClassItem item = new ClassItem(classId, classCode, subjectCode, semester, capacity, enrolled);
                            items.add(item);
                        } catch (Exception e) {
                            android.util.Log.e("LecturerClasses", "Error parsing class row: " + e.getMessage(), e);
                        }
                    }
                } finally {
                    c.close();
                }
            } else {
                android.util.Log.e("LecturerClasses", "Cursor is null from getClassesForLecturer()");
            }

            android.util.Log.d("LecturerClasses", "Total items loaded: " + items.size());
            
            if (items.isEmpty()) {
                android.util.Log.w("LecturerClasses", "No classes found for lecturer " + lecturerId);
                // Debug: Check assignments directly
                try {
                    android.database.Cursor debugAssignments = db.getReadableDatabase().rawQuery(
                        "SELECT class_id, lecturer_id FROM class_lecturers WHERE lecturer_id = ?",
                        new String[]{String.valueOf(lecturerId)}
                    );
                    if (debugAssignments != null) {
                        int assignmentCount = debugAssignments.getCount();
                        android.util.Log.d("LecturerClasses", "Direct query found " + assignmentCount + " assignments");
                        debugAssignments.close();
                    }
                } catch (Exception e) {
                    android.util.Log.e("LecturerClasses", "Error checking assignments: " + e.getMessage());
                }
                
                if (tvEmpty != null) {
                    tvEmpty.setText("Chưa có lớp học nào được phân công. Vui lòng liên hệ admin để được phân công lớp học.");
                    tvEmpty.setVisibility(View.VISIBLE);
                }
                if (rv != null) {
                    rv.setVisibility(View.GONE);
                }
            } else {
                android.util.Log.d("LecturerClasses", "Setting RecyclerView visible, tvEmpty gone");
                if (tvEmpty != null) {
                    tvEmpty.setVisibility(View.GONE);
                }
                
                adapter.update(items);
                android.util.Log.d("LecturerClasses", "Updated adapter with " + items.size() + " items");
                
                if (rv != null) {
                    rv.setVisibility(View.VISIBLE);
                    android.util.Log.d("LecturerClasses", "RecyclerView visibility: " + (rv.getVisibility() == View.VISIBLE ? "VISIBLE" : "GONE"));
                    
                    // Ensure RecyclerView is properly laid out
                    rv.post(() -> {
                        android.util.Log.d("LecturerClasses", "RecyclerView post check - item count: " + adapter.getItemCount() + ", width: " + rv.getWidth() + ", height: " + rv.getHeight());
                        if (adapter.getItemCount() > 0 && rv.getHeight() == 0) {
                            android.util.Log.w("LecturerClasses", "RecyclerView has items but height is 0! Forcing layout.");
                            rv.getLayoutParams().height = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
                            rv.requestLayout();
                        }
                    });
                }
            }
        } catch (Exception e) {
            android.util.Log.e("LecturerClasses", "Error loading classes: " + e.getMessage(), e);
            if (tvEmpty != null) {
                tvEmpty.setText("Lỗi khi tải danh sách lớp: " + e.getMessage());
                tvEmpty.setVisibility(View.VISIBLE);
            }
            if (rv != null) {
                rv.setVisibility(View.GONE);
            }
        }
    }

    private static class ClassItem {
        long classId;
        String classCode;
        String subjectCode;
        String semester;
        int capacity;
        int enrolled;

        ClassItem(long id, String code, String subject, String sem, int cap, int enr) {
            this.classId = id;
            this.classCode = code;
            this.subjectCode = subject;
            this.semester = sem;
            this.capacity = cap;
            this.enrolled = enr;
        }
    }

    private class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.VH> {
        private List<ClassItem> data = new ArrayList<>();

        void update(List<ClassItem> items) {
            android.util.Log.d("LecturerClasses", "Adapter.update() called with " + (items != null ? items.size() : 0) + " items");
            this.data = items != null ? items : new ArrayList<>();
            android.util.Log.d("LecturerClasses", "Adapter data size: " + this.data.size());
            notifyDataSetChanged();
            android.util.Log.d("LecturerClasses", "notifyDataSetChanged() called");
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            android.util.Log.d("LecturerClasses", "onCreateViewHolder called for viewType: " + viewType);
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_class, parent, false);
            if (v == null) {
                android.util.Log.e("LecturerClasses", "Failed to inflate item_class layout!");
            }
            VH holder = new VH(v);
            android.util.Log.d("LecturerClasses", "ViewHolder created: " + holder);
            return holder;
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            if (position < 0 || position >= data.size()) {
                android.util.Log.e("LecturerClasses", "Invalid position: " + position + ", data size: " + data.size());
                return;
            }
            ClassItem item = data.get(position);
            android.util.Log.d("LecturerClasses", "Binding item at position " + position + ": " + item.classCode);
            
            if (holder.tvClassCode != null) {
                holder.tvClassCode.setText(item.classCode != null && !item.classCode.isEmpty() ? item.classCode : "Class " + item.classId);
            } else {
                android.util.Log.e("LecturerClasses", "tvClassCode is null!");
            }
            
            // Combine subject, semester and capacity info
            StringBuilder info = new StringBuilder();
            if (item.subjectCode != null && !item.subjectCode.isEmpty()) {
                info.append(item.subjectCode);
            }
            if (item.semester != null && !item.semester.isEmpty()) {
                if (info.length() > 0) info.append(" - ");
                info.append("HK: ").append(item.semester);
            }
            if (info.length() > 0) info.append(" - ");
            info.append("Sĩ số: ").append(item.enrolled).append("/").append(item.capacity);
            
            if (holder.tvSubject != null) {
                holder.tvSubject.setText(info.toString());
            } else {
                android.util.Log.e("LecturerClasses", "tvSubject is null!");
            }

            holder.itemView.setOnClickListener(v -> {
                showAttendanceDialog(item.classId, item.classCode);
            });
        }

        @Override
        public int getItemCount() {
            int count = data != null ? data.size() : 0;
            android.util.Log.d("LecturerClasses", "getItemCount() returned: " + count);
            return count;
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvClassCode, tvSubject;

            VH(View itemView) {
                super(itemView);
                tvClassCode = itemView.findViewById(R.id.tv_class_code);
                tvSubject = itemView.findViewById(R.id.tv_class_subject);
                
                if (tvClassCode == null) {
                    android.util.Log.e("LecturerClasses", "tv_class_code not found in item layout!");
                }
                if (tvSubject == null) {
                    android.util.Log.e("LecturerClasses", "tv_class_subject not found in item layout!");
                }
            }
        }
    }

    private void showAttendanceDialog(long classId, String classCode) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_attendance, null);
        
        TextView tvClassName = dialogView.findViewById(R.id.tv_class_name);
        Spinner spinnerTimetable = dialogView.findViewById(R.id.spinner_timetable);
        RecyclerView rvStudents = dialogView.findViewById(R.id.rv_students);
        TextView tvEmptyStudents = dialogView.findViewById(R.id.tv_empty_students);
        Button btnSave = dialogView.findViewById(R.id.btn_save_attendance);
        
        tvClassName.setText("Lớp: " + (classCode != null && !classCode.isEmpty() ? classCode : "Class " + classId));
        
        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        
        List<TimetableItem> timetableEntries = new ArrayList<>();
        List<StudentItem> students = new ArrayList<>();
        Map<Long, Integer> attendanceMap = new HashMap<>();
        AttendanceDialogAdapter adapter = new AttendanceDialogAdapter(students, attendanceMap);
        rvStudents.setAdapter(adapter);
        
        final long[] selectedTimetableId = {-1};
        final long[] selectedClassDate = {-1};
        
        loadTimetableEntriesForDialog(classId, timetableEntries, spinnerTimetable);
        loadStudentsForDialog(classId, students, tvEmptyStudents, rvStudents, adapter);
        
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Điểm danh lớp")
                .setView(dialogView)
                .setNegativeButton("Đóng", null)
                .create();
        
        AlertDialog finalDialog = dialog;
        
        final boolean[] isInitialLoad = {true};
        spinnerTimetable.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (isInitialLoad[0]) {
                    isInitialLoad[0] = false;
                    return;
                }
                
                if (position > 0 && position <= timetableEntries.size()) {
                    TimetableItem item = timetableEntries.get(position - 1);
                    selectedTimetableId[0] = item.timetableId;
                    selectedClassDate[0] = item.classDate;
                    loadAttendanceForTimetable(selectedTimetableId[0], selectedClassDate[0], attendanceMap, adapter);
                } else {
                    selectedTimetableId[0] = -1;
                    selectedClassDate[0] = -1;
                    attendanceMap.clear();
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                selectedTimetableId[0] = -1;
                selectedClassDate[0] = -1;
            }
        });
        btnSave.setOnClickListener(v -> {
            if (selectedTimetableId[0] <= 0 || selectedClassDate[0] <= 0) {
                Toast.makeText(this, "Vui lòng chọn ngày học", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (attendanceMap.isEmpty()) {
                Toast.makeText(this, "Chưa có điểm danh nào để lưu", Toast.LENGTH_SHORT).show();
                return;
            }
            
            try {
                int saved = 0;
                int failed = 0;
                for (Map.Entry<Long, Integer> entry : attendanceMap.entrySet()) {
                    try {
                        long result = db.markAttendance(selectedTimetableId[0], entry.getKey(), entry.getValue(), selectedClassDate[0]);
                        if (result > 0) {
                            saved++;
                        } else {
                            failed++;
                        }
                    } catch (Exception e) {
                        android.util.Log.e("LecturerClasses", "Error saving attendance for student " + entry.getKey() + ": " + e.getMessage());
                        failed++;
                    }
                }
                
                if (failed > 0) {
                    Toast.makeText(this, "Đã lưu " + saved + " sinh viên. Lỗi: " + failed, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Đã lưu điểm danh cho " + saved + " sinh viên", Toast.LENGTH_SHORT).show();
                    finalDialog.dismiss();
                }
            } catch (Exception e) {
                android.util.Log.e("LecturerClasses", "Error saving attendance: " + e.getMessage(), e);
                Toast.makeText(this, "Lỗi khi lưu điểm danh", Toast.LENGTH_SHORT).show();
            }
        });
        
        dialog.show();
    }
    
    private void loadTimetableEntriesForDialog(long classId, List<TimetableItem> timetableEntries, Spinner spinner) {
        if (classId <= 0) return;
        
        try {
            Cursor c = db.getTimetableForClass(classId);
            timetableEntries.clear();
            
            java.util.Calendar today = java.util.Calendar.getInstance();
            today.set(java.util.Calendar.HOUR_OF_DAY, 0);
            today.set(java.util.Calendar.MINUTE, 0);
            today.set(java.util.Calendar.SECOND, 0);
            today.set(java.util.Calendar.MILLISECOND, 0);
            long todayMillis = today.getTimeInMillis();
            
            if (c != null) {
                try {
                    while (c.moveToNext()) {
                        try {
                            long tid = c.getLong(c.getColumnIndexOrThrow(Constants.COL_TIMETABLE_ID));
                            
                            // Calculate class dates for this timetable entry
                            java.util.List<Long> classDates = db.calculateClassDates(tid);
                            
                            // Only add dates that haven't passed (>= today)
                            for (Long classDate : classDates) {
                                if (classDate >= todayMillis) {
                                    int day = c.getInt(c.getColumnIndexOrThrow(Constants.COL_TIMETABLE_DAY));
                                    int start = c.getInt(c.getColumnIndexOrThrow(Constants.COL_TIMETABLE_START));
                                    int end = c.getInt(c.getColumnIndexOrThrow(Constants.COL_TIMETABLE_END));
                                    String room = "";
                                    try {
                                        int roomIndex = c.getColumnIndexOrThrow(Constants.COL_TIMETABLE_ROOM);
                                        if (!c.isNull(roomIndex)) {
                                            room = c.getString(roomIndex);
                                        }
                                    } catch (Exception ignored) {}
                                    
                                    java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
                                    String dateStr = dateFormat.format(new java.util.Date(classDate));
                                    String dayName = dayName(day);
                                    String timeStr = formatTime(start) + "-" + formatTime(end);
                                    String display = dateStr + " (" + dayName + ") " + timeStr + " - " + (room != null && !room.isEmpty() ? room : "N/A");
                                    
                                    TimetableItem item = new TimetableItem(tid, day, start, end, room, display, classDate);
                                    timetableEntries.add(item);
                                }
                            }
                        } catch (Exception e) {
                            android.util.Log.e("LecturerClasses", "Error parsing timetable entry: " + e.getMessage());
                        }
                    }
                } finally {
                    c.close();
                }
            }
            
            // Sort by date (earliest first)
            timetableEntries.sort((a, b) -> Long.compare(a.classDate, b.classDate));
            
            List<String> items = new ArrayList<>();
            items.add("Chọn ngày học...");
            for (TimetableItem item : timetableEntries) {
                items.add(item.display);
            }
            
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);
        } catch (Exception e) {
            android.util.Log.e("LecturerClasses", "Error loading timetable entries: " + e.getMessage(), e);
        }
    }
    
    private void loadStudentsForDialog(long classId, List<StudentItem> students, TextView tvEmpty, RecyclerView rv, AttendanceDialogAdapter adapter) {
        if (classId <= 0) {
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
            return;
        }
        
        try {
            Cursor c = db.getStudentsInClass(classId);
            students.clear();
            
            if (c != null) {
                try {
                    while (c.moveToNext()) {
                        try {
                            long studentId = c.getLong(c.getColumnIndexOrThrow(Constants.COL_USER_ID));
                            String name = "";
                            String email = "";
                            String heCode = "";
                            
                            try {
                                int nameIndex = c.getColumnIndexOrThrow(Constants.COL_USER_NAME);
                                if (!c.isNull(nameIndex)) {
                                    name = c.getString(nameIndex);
                                }
                            } catch (Exception ignored) {}
                            
                            try {
                                int emailIndex = c.getColumnIndexOrThrow(Constants.COL_USER_EMAIL);
                                if (!c.isNull(emailIndex)) {
                                    email = c.getString(emailIndex);
                                }
                            } catch (Exception ignored) {}
                            
                            try {
                                int heIndex = c.getColumnIndexOrThrow(Constants.COL_USER_HE);
                                if (!c.isNull(heIndex)) {
                                    heCode = c.getString(heIndex);
                                }
                            } catch (Exception ignored) {}
                            
                            StudentItem item = new StudentItem(studentId, name, email, heCode);
                            students.add(item);
                        } catch (Exception e) {
                            android.util.Log.e("LecturerClasses", "Error parsing student: " + e.getMessage());
                        }
                    }
                } finally {
                    c.close();
                }
            }
            
            if (students.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
                rv.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.GONE);
                rv.setVisibility(View.VISIBLE);
                adapter.notifyDataSetChanged();
            }
        } catch (Exception e) {
            android.util.Log.e("LecturerClasses", "Error loading students: " + e.getMessage(), e);
            tvEmpty.setText("Lỗi khi tải danh sách sinh viên");
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
        }
    }
    
    private void loadAttendanceForTimetable(long timetableId, long classDate, Map<Long, Integer> attendanceMap, AttendanceDialogAdapter adapter) {
        if (timetableId <= 0 || classDate <= 0) {
            attendanceMap.clear();
            adapter.notifyDataSetChanged();
            return;
        }
        
        try {
            Cursor c = db.getAttendanceForTimetableAndDate(timetableId, classDate);
            attendanceMap.clear();
            
            if (c != null) {
                try {
                    while (c.moveToNext()) {
                        try {
                            long studentId = c.getLong(c.getColumnIndexOrThrow(Constants.COL_ATT_STUDENT_ID));
                            int status = c.getInt(c.getColumnIndexOrThrow(Constants.COL_ATT_STATUS));
                            attendanceMap.put(studentId, status);
                        } catch (Exception e) {
                            android.util.Log.e("LecturerClasses", "Error parsing attendance: " + e.getMessage());
                        }
                    }
                } finally {
                    c.close();
                }
            }
            adapter.notifyDataSetChanged();
        } catch (Exception e) {
            android.util.Log.e("LecturerClasses", "Error loading attendance: " + e.getMessage(), e);
        }
    }
    
    private String dayName(int d) {
        switch (d) {
            case 1: return "T2";
            case 2: return "T3";
            case 3: return "T4";
            case 4: return "T5";
            case 5: return "T6";
            case 6: return "T7";
            case 7: return "CN";
            default: return "Thứ " + d;
        }
    }
    
    private String formatTime(int t) {
        if (t <= 12) return "Tiết " + t;
        int hh = t / 60;
        int mm = t % 60;
        return String.format("%02d:%02d", hh, mm);
    }
    
    private static class TimetableItem {
        long timetableId;
        int day, start, end;
        String room, display;
        long classDate; // ngày học cụ thể (timestamp)
        
        TimetableItem(long tid, int d, int s, int e, String r, String disp) {
            this.timetableId = tid;
            this.day = d;
            this.start = s;
            this.end = e;
            this.room = r;
            this.display = disp;
            this.classDate = 0;
        }
        
        TimetableItem(long tid, int d, int s, int e, String r, String disp, long classDate) {
            this.timetableId = tid;
            this.day = d;
            this.start = s;
            this.end = e;
            this.room = r;
            this.display = disp;
            this.classDate = classDate;
        }
    }
    
    private static class StudentItem {
        long studentId;
        String name, email, studentCode;
        
        StudentItem(long id, String n, String e, String code) {
            this.studentId = id;
            this.name = n;
            this.email = e;
            this.studentCode = code;
        }
    }
    
    private class AttendanceDialogAdapter extends RecyclerView.Adapter<AttendanceDialogAdapter.VH> {
        private List<StudentItem> students;
        private Map<Long, Integer> attendanceMap;
        
        AttendanceDialogAdapter(List<StudentItem> students, Map<Long, Integer> attendanceMap) {
            this.students = students;
            this.attendanceMap = attendanceMap;
        }
        
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_attendance, parent, false);
            return new VH(v);
        }
        
        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            StudentItem student = students.get(position);
            holder.tvName.setText(student.name != null && !student.name.isEmpty() ? student.name : "N/A");
            holder.tvCode.setText("Mã SV: " + (student.studentCode != null && !student.studentCode.isEmpty() ? student.studentCode : "N/A"));
            
            Integer status = attendanceMap.get(student.studentId);
            if (status != null) {
                if (status == 1) {
                    holder.rbPresent.setChecked(true);
                } else {
                    holder.rbAbsent.setChecked(true);
                }
            } else {
                holder.rgAttendance.clearCheck();
            }
            
            holder.rgAttendance.setOnCheckedChangeListener(null);
            holder.rgAttendance.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.rb_present) {
                    attendanceMap.put(student.studentId, 1);
                } else if (checkedId == R.id.rb_absent) {
                    attendanceMap.put(student.studentId, 0);
                }
            });
        }
        
        @Override
        public int getItemCount() {
            return students.size();
        }
        
        class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvCode;
            RadioGroup rgAttendance;
            RadioButton rbPresent, rbAbsent;
            
            VH(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tv_student_name);
                tvCode = itemView.findViewById(R.id.tv_student_code);
                rgAttendance = itemView.findViewById(R.id.rg_attendance);
                rbPresent = itemView.findViewById(R.id.rb_present);
                rbAbsent = itemView.findViewById(R.id.rb_absent);
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

