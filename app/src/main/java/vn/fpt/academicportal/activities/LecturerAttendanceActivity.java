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

public class LecturerAttendanceActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private RecyclerView rv;
    private TextView tvEmpty, tvClassName;
    private Spinner spinnerTimetable;
    private Button btnSave;
    private long classId = -1;
    private String classCode = "";
    private List<StudentItem> students = new ArrayList<>();
    private List<TimetableItem> timetableEntries = new ArrayList<>();
    private Map<Long, Integer> attendanceMap = new HashMap<>(); // studentId -> status (1=present, 0=absent)
    private AttendanceAdapter adapter;
    private long selectedTimetableId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lecturer_attendance);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Điểm danh");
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
        rv = findViewById(R.id.rv_students);
        tvEmpty = findViewById(R.id.tv_empty);
        tvClassName = findViewById(R.id.tv_class_name);
        spinnerTimetable = findViewById(R.id.spinner_timetable);
        btnSave = findViewById(R.id.btn_save);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttendanceAdapter();
        rv.setAdapter(adapter);

        btnSave.setOnClickListener(v -> saveAttendance());

        classId = getIntent().getLongExtra("class_id", -1);
        classCode = getIntent().getStringExtra("class_code");
        if (classCode == null) classCode = "";

        tvClassName.setText("Lớp: " + (classCode.isEmpty() ? "Class " + classId : classCode));

        loadTimetableEntries();
        loadStudents();

        // Use a flag to prevent loading on initial spinner setup
        final boolean[] isInitialLoad = {true};
        spinnerTimetable.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                // Skip the first call (when spinner is initialized)
                if (isInitialLoad[0]) {
                    isInitialLoad[0] = false;
                    return;
                }
                
                if (position > 0 && position <= timetableEntries.size()) {
                    selectedTimetableId = timetableEntries.get(position - 1).timetableId;
                    loadAttendanceForTimetable(selectedTimetableId);
                    adapter.notifyDataSetChanged();
                } else {
                    selectedTimetableId = -1;
                    attendanceMap.clear();
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                selectedTimetableId = -1;
            }
        });
    }

    private void loadTimetableEntries() {
        if (classId <= 0) {
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
            return;
        }
        
        try {
            Cursor c = db.getTimetableForClass(classId);
            timetableEntries.clear();

            if (c != null) {
                try {
                    while (c.moveToNext()) {
                        try {
                            long tid = c.getLong(c.getColumnIndexOrThrow(Constants.COL_TIMETABLE_ID));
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

                            String dayName = dayName(day);
                            String timeStr = formatTime(start) + "-" + formatTime(end);
                            String display = dayName + " " + timeStr + " - " + (room != null && !room.isEmpty() ? room : "N/A");

                            TimetableItem item = new TimetableItem(tid, day, start, end, room, display);
                            timetableEntries.add(item);
                        } catch (Exception e) {
                            android.util.Log.e("LecturerAttendance", "Error parsing timetable entry: " + e.getMessage());
                        }
                    }
                } finally {
                    c.close();
                }
            }

            List<String> items = new ArrayList<>();
            items.add("Chọn buổi học...");
            for (TimetableItem item : timetableEntries) {
                items.add(item.display);
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerTimetable.setAdapter(adapter);
        } catch (Exception e) {
            android.util.Log.e("LecturerAttendance", "Error loading timetable entries: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi khi tải danh sách buổi học", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadStudents() {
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
                            android.util.Log.e("LecturerAttendance", "Error parsing student: " + e.getMessage());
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
            android.util.Log.e("LecturerAttendance", "Error loading students: " + e.getMessage(), e);
            tvEmpty.setText("Lỗi khi tải danh sách sinh viên");
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
        }
    }

    private void loadAttendanceForTimetable(long timetableId) {
        if (timetableId <= 0) {
            attendanceMap.clear();
            return;
        }

        try {
            Cursor c = db.getAttendanceForTimetable(timetableId);
            attendanceMap.clear();

            if (c != null) {
                try {
                    while (c.moveToNext()) {
                        try {
                            long studentId = c.getLong(c.getColumnIndexOrThrow(Constants.COL_ATT_STUDENT_ID));
                            int status = c.getInt(c.getColumnIndexOrThrow(Constants.COL_ATT_STATUS));
                            attendanceMap.put(studentId, status);
                        } catch (Exception e) {
                            android.util.Log.e("LecturerAttendance", "Error parsing attendance: " + e.getMessage());
                        }
                    }
                } finally {
                    c.close();
                }
            }
        } catch (Exception e) {
            android.util.Log.e("LecturerAttendance", "Error loading attendance: " + e.getMessage(), e);
        }
    }

    private void saveAttendance() {
        if (selectedTimetableId <= 0) {
            Toast.makeText(this, "Vui lòng chọn buổi học", Toast.LENGTH_SHORT).show();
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
                    long result = db.markAttendance(selectedTimetableId, entry.getKey(), entry.getValue());
                    if (result > 0) {
                        saved++;
                    } else {
                        failed++;
                    }
                } catch (Exception e) {
                    android.util.Log.e("LecturerAttendance", "Error saving attendance for student " + entry.getKey() + ": " + e.getMessage());
                    failed++;
                }
            }

            if (failed > 0) {
                Toast.makeText(this, "Đã lưu " + saved + " sinh viên. Lỗi: " + failed, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Đã lưu điểm danh cho " + saved + " sinh viên", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            android.util.Log.e("LecturerAttendance", "Error saving attendance: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi khi lưu điểm danh", Toast.LENGTH_SHORT).show();
        }
    }

    private String dayName(int d) {
        switch (d) {
            case 1: return "CN";
            case 2: return "T2";
            case 3: return "T3";
            case 4: return "T4";
            case 5: return "T5";
            case 6: return "T6";
            case 7: return "T7";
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

        TimetableItem(long tid, int d, int s, int e, String r, String disp) {
            this.timetableId = tid;
            this.day = d;
            this.start = s;
            this.end = e;
            this.room = r;
            this.display = disp;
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

    private class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_attendance, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            StudentItem student = students.get(position);
            holder.tvName.setText(student.name);
            holder.tvCode.setText("Mã SV: " + (student.studentCode != null && !student.studentCode.isEmpty() ? student.studentCode : "N/A"));

            // Set current attendance status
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

            // Handle radio button changes
            holder.rgAttendance.setOnCheckedChangeListener(null); // Clear listener to avoid recursion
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

