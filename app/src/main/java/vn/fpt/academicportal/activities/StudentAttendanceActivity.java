package vn.fpt.academicportal.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import vn.fpt.academicportal.R;
import vn.fpt.academicportal.database.DatabaseHelper;
import vn.fpt.academicportal.utils.Constants;
import android.database.Cursor;
import java.util.ArrayList;
import java.util.List;

public class StudentAttendanceActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private RecyclerView rvClasses;
    private TextView tvEmpty;
    private ClassAdapter adapter;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_attendance);
        
        Toolbar tb = findViewById(R.id.toolbar);
        if (tb != null) {
            tb.setTitle("Điểm danh");
            setSupportActionBar(tb);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setHomeAsUpIndicator(android.R.drawable.ic_media_previous);
            }
        }
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);
        rvClasses = findViewById(R.id.rv_classes);
        tvEmpty = findViewById(R.id.tv_empty);

        rvClasses.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ClassAdapter(new ArrayList<>());
        rvClasses.setAdapter(adapter);

        String email = getIntent() != null ? getIntent().getStringExtra("user_email") : null;
        if (email != null) {
            Cursor cu = db.getUserByEmail(email);
            if (cu != null && cu.moveToFirst()) {
                userId = cu.getLong(cu.getColumnIndexOrThrow(Constants.COL_USER_ID));
            }
            if (cu != null) cu.close();
        }

        loadClasses();
    }

    private void loadClasses() {
        if (userId <= 0) {
            tvEmpty.setText("Không tìm thấy thông tin người dùng. Vui lòng đăng nhập lại.");
            tvEmpty.setVisibility(View.VISIBLE);
            rvClasses.setVisibility(View.GONE);
            return;
        }

        List<ClassItem> items = new ArrayList<>();
        Cursor c = db.getClassesForStudent(userId);
        if (c != null) {
            try {
                while (c.moveToNext()) {
                    try {
                        long classId = c.getLong(c.getColumnIndexOrThrow(Constants.COL_CLASS_ID));
                        String classCode = "";
                        String subjectCode = "";
                        
                        try {
                            int codeIndex = c.getColumnIndexOrThrow(Constants.COL_CLASS_CODE);
                            if (!c.isNull(codeIndex)) {
                                classCode = c.getString(codeIndex);
                            }
                        } catch (Exception ignored) {}
                        
                        try {
                            int subjIndex = c.getColumnIndexOrThrow(Constants.COL_CLASS_SUBJECT);
                            if (!c.isNull(subjIndex)) {
                                subjectCode = c.getString(subjIndex);
                            }
                        } catch (Exception ignored) {}
                        
                        if (classCode == null) classCode = "";
                        if (subjectCode == null) subjectCode = "";
                        
                        ClassItem item = new ClassItem(classId, classCode, subjectCode);
                        items.add(item);
                    } catch (Exception e) {
                        android.util.Log.e("StudentAttendance", "Error parsing class: " + e.getMessage());
                    }
                }
            } finally {
                c.close();
            }
        }

        if (items.isEmpty()) {
            tvEmpty.setText("Bạn chưa được đăng ký vào lớp học nào. Vui lòng liên hệ quản trị viên.");
            tvEmpty.setVisibility(View.VISIBLE);
            rvClasses.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvClasses.setVisibility(View.VISIBLE);
            adapter.update(items);
        }
    }

    private void showAttendanceDetail(long classId, String classCode) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_student_attendance_detail, null);
        
        TextView tvClassName = dialogView.findViewById(R.id.tv_class_name);
        RecyclerView rvAttendance = dialogView.findViewById(R.id.rv_attendance);
        TextView tvEmptyAttendance = dialogView.findViewById(R.id.tv_empty_attendance);
        
        tvClassName.setText("Lớp: " + (classCode != null && !classCode.isEmpty() ? classCode : "Class " + classId));
        
        rvAttendance.setLayoutManager(new LinearLayoutManager(this));
        
        List<AttendanceItem> attendanceItems = new ArrayList<>();
        AttendanceDetailAdapter attendanceAdapter = new AttendanceDetailAdapter(attendanceItems);
        rvAttendance.setAdapter(attendanceAdapter);
        
        loadAttendanceDetails(classId, attendanceItems, tvEmptyAttendance, rvAttendance, attendanceAdapter);
        
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Chi tiết điểm danh")
                .setView(dialogView)
                .setNegativeButton("Đóng", null)
                .create();
        
        dialog.show();
    }

    private void loadAttendanceDetails(long classId, List<AttendanceItem> items, TextView tvEmpty, RecyclerView rv, AttendanceDetailAdapter adapter) {
        if (classId <= 0 || userId <= 0) {
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
            return;
        }

        items.clear();
        Cursor c = db.getTimetableForClass(classId);
        if (c != null) {
            try {
                java.util.Map<Long, AttendanceItem> dateMap = new java.util.HashMap<>();
                java.util.Map<Long, Integer> attendanceStatusMap = new java.util.HashMap<>();
                
                Cursor attCursor = db.getStudentAttendanceForClass(userId, classId);
                if (attCursor != null) {
                    try {
                        while (attCursor.moveToNext()) {
                            try {
                                int statusIndex = attCursor.getColumnIndex(Constants.COL_ATT_STATUS);
                                int classDateIndex = attCursor.getColumnIndex(Constants.COL_ATT_CLASS_DATE);
                                if (statusIndex >= 0 && !attCursor.isNull(statusIndex) && 
                                    classDateIndex >= 0 && !attCursor.isNull(classDateIndex)) {
                                    long attClassDate = attCursor.getLong(classDateIndex);
                                    int status = attCursor.getInt(statusIndex);
                                    attendanceStatusMap.put(attClassDate, status);
                                }
                            } catch (Exception e) {
                                android.util.Log.e("StudentAttendance", "Error parsing attendance status: " + e.getMessage());
                            }
                        }
                    } finally {
                        attCursor.close();
                    }
                }
                
                while (c.moveToNext()) {
                    try {
                        long timetableId = c.getLong(c.getColumnIndexOrThrow(Constants.COL_TIMETABLE_ID));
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
                        
                        java.util.List<Long> classDates = db.calculateClassDates(timetableId);
                        
                        for (Long classDate : classDates) {
                            if (!dateMap.containsKey(classDate)) {
                                String dayName = dayName(day);
                                String timeStr = formatTime(start) + "-" + formatTime(end);
                                String roomStr = (room != null && !room.isEmpty()) ? room : "N/A";
                                
                                int status = attendanceStatusMap.containsKey(classDate) ? 
                                            attendanceStatusMap.get(classDate) : -1;
                                
                                AttendanceItem item = new AttendanceItem(classDate, dayName, timeStr, roomStr, status);
                                dateMap.put(classDate, item);
                            }
                        }
                    } catch (Exception e) {
                        android.util.Log.e("StudentAttendance", "Error parsing timetable: " + e.getMessage());
                    }
                }
                
                items.addAll(dateMap.values());
                items.sort((a, b) -> Long.compare(a.classDate, b.classDate));
            } finally {
                c.close();
            }
        }

        if (items.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rv.setVisibility(View.VISIBLE);
            adapter.notifyDataSetChanged();
        }
    }

    private String dayName(int day) {
        String[] days = {"", "Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "Chủ nhật"};
        if (day >= 1 && day <= 7) return days[day];
        return "Thứ " + day;
    }

    private String formatTime(int period) {
        int hour = 7 + (period - 1) * 2;
        int minute = 30;
        return String.format("%02d:%02d", hour, minute);
    }

    private static class ClassItem {
        long classId;
        String classCode;
        String subjectCode;

        ClassItem(long id, String code, String subject) {
            this.classId = id;
            this.classCode = code;
            this.subjectCode = subject;
        }
    }

    private class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.VH> {
        private List<ClassItem> data;

        ClassAdapter(List<ClassItem> items) {
            this.data = items;
        }

        void update(List<ClassItem> items) {
            this.data = items;
            notifyDataSetChanged();
        }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_class, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH holder, int position) {
            ClassItem item = data.get(position);
            holder.tvClassCode.setText(item.classCode != null && !item.classCode.isEmpty() ? item.classCode : "Class " + item.classId);
            
            String subjectText = item.subjectCode != null && !item.subjectCode.isEmpty() ? item.subjectCode : "(Chưa có môn học)";
            holder.tvSubject.setText(subjectText);

            holder.itemView.setOnClickListener(v -> showAttendanceDetail(item.classId, item.classCode));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvClassCode, tvSubject;

            VH(View itemView) {
                super(itemView);
                tvClassCode = itemView.findViewById(R.id.tv_class_code);
                tvSubject = itemView.findViewById(R.id.tv_subject);
            }
        }
    }

    private static class AttendanceItem {
        long classDate;
        String dayName;
        String time;
        String room;
        int status;

        AttendanceItem(long date, String day, String time, String room, int status) {
            this.classDate = date;
            this.dayName = day;
            this.time = time;
            this.room = room;
            this.status = status;
        }
    }

    private class AttendanceDetailAdapter extends RecyclerView.Adapter<AttendanceDetailAdapter.VH> {
        private List<AttendanceItem> data;

        AttendanceDetailAdapter(List<AttendanceItem> items) {
            this.data = items;
        }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance_detail, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH holder, int position) {
            AttendanceItem item = data.get(position);
            
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
            holder.tvDate.setText(dateFormat.format(new java.util.Date(item.classDate)));
            
            String statusText = "Chưa điểm danh";
            int statusColor = 0xFF757575;
            int bgColor = 0xFFE0E0E0;
            
            if (item.status == 1) {
                statusText = "Có mặt";
                statusColor = 0xFF4CAF50;
                bgColor = 0xFFE8F5E9;
            } else if (item.status == 0) {
                statusText = "Vắng mặt";
                statusColor = 0xFFF44336;
                bgColor = 0xFFFFEBEE;
            }
            
            holder.tvStatus.setText(statusText);
            holder.tvStatus.setTextColor(statusColor);
            holder.tvStatus.setBackgroundColor(bgColor);
            
            holder.tvTimeRoom.setText(item.dayName + ", " + item.time + " - " + item.room);
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvDate, tvStatus, tvTimeRoom;

            VH(View itemView) {
                super(itemView);
                tvDate = itemView.findViewById(R.id.tv_date);
                tvStatus = itemView.findViewById(R.id.tv_status);
                tvTimeRoom = itemView.findViewById(R.id.tv_time_room);
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

