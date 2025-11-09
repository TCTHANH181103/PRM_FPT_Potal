package vn.fpt.academicportal.activities;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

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
import java.util.List;

import vn.fpt.academicportal.R;
import vn.fpt.academicportal.database.DatabaseHelper;

public class StudentTimetableActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private RecyclerView rv;
    private TextView tvEmpty;
    private TextView tvWeekLabel;
    private ImageButton btnPrev, btnNext;
    private int currentWeek = 1;
    private long userId = -1;
    private TimetableAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_timetable);
        
        Toolbar tb = findViewById(R.id.toolbar);
        if (tb != null) {
            tb.setTitle("Lịch học");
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

        rv = findViewById(R.id.rv_timetable);
        tvEmpty = findViewById(R.id.tv_empty);
        tvWeekLabel = findViewById(R.id.tv_week_label);
        btnPrev = findViewById(R.id.btn_prev_week);
        btnNext = findViewById(R.id.btn_next_week);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TimetableAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        // get logged-in user email from intent (MainActivity forwards it)
        String email = getIntent() != null ? getIntent().getStringExtra("user_email") : null;
        if (email != null) {
            Cursor cu = db.getUserByEmail(email);
            if (cu != null && cu.moveToFirst()) {
                userId = cu.getLong(cu.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_ID));
            }
            if (cu != null) cu.close();
        }

        updateWeekLabel();
        loadTimetable();

        btnPrev.setOnClickListener(v -> {
            if (currentWeek > 1) currentWeek--;
            updateWeekLabel();
            loadTimetable();
        });
        btnNext.setOnClickListener(v -> {
            currentWeek++;
            updateWeekLabel();
            loadTimetable();
        });
    }

    private void updateWeekLabel() {
        tvWeekLabel.setText("Tuần " + currentWeek);
    }

    private void loadTimetable() {
        if (userId <= 0) {
            tvEmpty.setText("Không tìm thấy thông tin người dùng. Vui lòng đăng nhập lại.");
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
            return;
        }
        
        Cursor c = db.getTimetableForStudentWeek(userId, currentWeek);
        List<TimetableItem> items = new ArrayList<>();
        if (c != null) {
            try {
                int count = c.getCount();
                Log.d("StudentTimetable", "Found " + count + " timetable entries for week " + currentWeek);
                
                while (c.moveToNext()) {
                    try {
                        long tid = c.getLong(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ID));
                        long classId = c.getLong(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_CLASS_ID));
                        int day = c.getInt(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_DAY));
                        int start = c.getInt(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START));
                        int end = c.getInt(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_END));
                        
                        int roomIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ROOM);
                        String room = c.isNull(roomIndex) ? "" : c.getString(roomIndex);
                        if (room == null) room = "";
                        
                        int ws = 1; int we = 1;
                        try { 
                            int wsIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_START);
                            if (!c.isNull(wsIndex)) {
                                ws = c.getInt(wsIndex);
                            }
                        } catch (Exception e) {
                            Log.w("StudentTimetable", "Error reading week_start: " + e.getMessage());
                        }
                        try { 
                            int weIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_END);
                            if (!c.isNull(weIndex)) {
                                we = c.getInt(weIndex);
                            }
                        } catch (Exception e) {
                            Log.w("StudentTimetable", "Error reading week_end: " + e.getMessage());
                        }
                        
                        // Calculate class date for current week
                        long classDate = 0;
                        try {
                            int startDateIndex = c.getColumnIndex(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START_DATE);
                            if (startDateIndex >= 0 && !c.isNull(startDateIndex)) {
                                long startDate = c.getLong(startDateIndex);
                                if (startDate > 0 && currentWeek >= ws && currentWeek <= we) {
                                    // Calculate date for current week: startDate + (currentWeek - ws) * 7 days
                                    classDate = startDate + ((long)(currentWeek - ws) * 7L * 24L * 60L * 60L * 1000L);
                                }
                            }
                        } catch (Exception e) {
                            Log.w("StudentTimetable", "Error reading start_date: " + e.getMessage());
                        }

                        // get class info
                        String classCode = "";
                        String subjectCode = "";
                        Cursor cc = null;
                        try {
                            cc = db.getClassById(classId);
                            if (cc != null && cc.moveToFirst()) {
                                try { 
                                    int codeIndex = cc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_CLASS_CODE);
                                    if (!cc.isNull(codeIndex)) {
                                        classCode = cc.getString(codeIndex);
                                    }
                                } catch (Exception e) {
                                    Log.w("StudentTimetable", "Error reading class_code: " + e.getMessage());
                                }
                                try { 
                                    int subjIndex = cc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_CLASS_SUBJECT);
                                    if (!cc.isNull(subjIndex)) {
                                        subjectCode = cc.getString(subjIndex);
                                    }
                                } catch (Exception e) {
                                    Log.w("StudentTimetable", "Error reading subject_code: " + e.getMessage());
                                }
                            }
                        } catch (Exception e) {
                            Log.e("StudentTimetable", "Error getting class info for classId " + classId + ": " + e.getMessage());
                        } finally {
                            if (cc != null) cc.close();
                        }

                        // lecturer names
                        String lecturers = null;
                        try {
                            lecturers = db.getAssignedLecturerNames(classId);
                        } catch (Exception e) {
                            Log.w("StudentTimetable", "Error getting lecturers: " + e.getMessage());
                        }

                        TimetableItem it = new TimetableItem(tid, classId, classCode, subjectCode, day, start, end, room, ws, we, lecturers, classDate);
                        items.add(it);
                        Log.d("StudentTimetable", "Added item: " + classCode + " - " + subjectCode);
                    } catch (Exception e) {
                        Log.e("StudentTimetable", "Error parsing timetable row: " + e.getMessage(), e);
                        // Continue to next row instead of breaking
                    }
                }
            } finally {
                c.close();
            }
        } else {
            Log.d("StudentTimetable", "Cursor is null for userId=" + userId + ", week=" + currentWeek);
        }
        
        Log.d("StudentTimetable", "Total items parsed: " + items.size());

        if (items.isEmpty()) {
            // Check if student is enrolled in any classes
            boolean hasEnrollments = db.hasStudentEnrollments(userId);
            
            if (!hasEnrollments) {
                tvEmpty.setText("Bạn chưa được đăng ký vào lớp học nào. Vui lòng liên hệ quản trị viên.");
            } else {
                tvEmpty.setText("Tuần " + currentWeek + " không có lịch học. Vui lòng thử tuần khác.");
            }
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rv.setVisibility(View.VISIBLE);
            adapter.update(items);
            Log.d("StudentTimetable", "Updated adapter with " + items.size() + " items, adapter itemCount: " + adapter.getItemCount());
        }
    }

    private static class TimetableItem {
        long timetableId;
        long classId;
        String classCode;
        String subjectCode;
        int day;
        int start;
        int end;
        String room;
        int weekStart;
        int weekEnd;
        String lecturers;
        long classDate; // ngày học cụ thể (timestamp)

        TimetableItem(long tid, long cid, String ccode, String scode, int day, int start, int end, String room, int ws, int we, String lecturers) {
            this(tid, cid, ccode, scode, day, start, end, room, ws, we, lecturers, 0);
        }
        
        TimetableItem(long tid, long cid, String ccode, String scode, int day, int start, int end, String room, int ws, int we, String lecturers, long classDate) {
            this.timetableId = tid;
            this.classId = cid;
            this.classCode = ccode;
            this.subjectCode = scode;
            this.day = day; this.start = start; this.end = end; this.room = room; this.weekStart = ws; this.weekEnd = we; this.lecturers = lecturers; this.classDate = classDate;
        }
    }

    private class TimetableAdapter extends RecyclerView.Adapter<TimetableAdapter.VH> {
        private List<TimetableItem> data;

        TimetableAdapter(List<TimetableItem> items) { this.data = items; }

        void update(List<TimetableItem> items) { this.data = items; notifyDataSetChanged(); }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_timetable_entry, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            if (data == null || position >= data.size()) {
                Log.e("StudentTimetable", "Invalid position in adapter: " + position + ", data size: " + (data == null ? 0 : data.size()));
                return;
            }
            TimetableItem it = data.get(position);
            try {
                holder.tvClassCode.setText(it.classCode != null && !it.classCode.isEmpty() ? it.classCode : "Class " + it.classId);
                String dayName = dayName(it.day);
                String roomText = (it.room != null && !it.room.isEmpty()) ? it.room : "(Chưa có phòng)";
                String subjectText = (it.subjectCode != null && !it.subjectCode.isEmpty()) ? it.subjectCode : "(Chưa có môn học)";
                
                // Format date if available
                String dateStr = "";
                if (it.classDate > 0) {
                    java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
                    dateStr = dateFormat.format(new java.util.Date(it.classDate)) + " - ";
                }
                
                holder.tvSubjRoomTime.setText(subjectText + " - " + roomText + " - " + dateStr + dayName + " " + formatTime(it.start) + "-" + formatTime(it.end));
                holder.tvLecturer.setText(it.lecturers != null && !it.lecturers.isEmpty() ? "Giảng viên: " + it.lecturers : "Giảng viên: (Chưa có)");

                holder.itemView.setOnClickListener(v -> showDetailDialog(it));
            } catch (Exception e) {
                Log.e("StudentTimetable", "Error binding view holder at position " + position + ": " + e.getMessage(), e);
            }
        }

        @Override
        public int getItemCount() { return data == null ? 0 : data.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvClassCode, tvSubjRoomTime, tvLecturer;
            VH(View itemView) {
                super(itemView);
                tvClassCode = itemView.findViewById(R.id.tv_class_code);
                tvSubjRoomTime = itemView.findViewById(R.id.tv_subj_room_time);
                tvLecturer = itemView.findViewById(R.id.tv_lecturer);
            }
        }
    }

    private void showDetailDialog(TimetableItem it) {
        StringBuilder sb = new StringBuilder();
        sb.append("Lớp học: ").append(it.classCode == null || it.classCode.isEmpty() ? it.classId : it.classCode).append("\n");
        sb.append("Môn học: ").append(it.subjectCode == null ? "(Chưa có)" : it.subjectCode).append("\n");
        
        // Show date if available
        if (it.classDate > 0) {
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
            sb.append("Ngày học: ").append(dateFormat.format(new java.util.Date(it.classDate))).append("\n");
        }
        
        sb.append("Thứ: ").append(dayName(it.day)).append("\n");
        sb.append("Giờ học: ").append(formatTime(it.start)).append(" - ").append(formatTime(it.end)).append("\n");
        sb.append("Phòng: ").append(it.room == null || it.room.isEmpty() ? "(Chưa có)" : it.room).append("\n");
        sb.append("Tuần: ").append(it.weekStart).append(" - ").append(it.weekEnd).append("\n");
        sb.append("Giảng viên: ").append(it.lecturers == null || it.lecturers.isEmpty() ? "(Chưa có)" : it.lecturers).append("\n");

        new AlertDialog.Builder(this)
                .setTitle("Chi tiết lớp học")
                .setMessage(sb.toString())
                .setPositiveButton("Đóng", null)
                .show();
    }

    private String dayName(int d) {
        switch (d) {
            case 1: return "CN"; // Chủ nhật
            case 2: return "T2"; // Thứ 2
            case 3: return "T3"; // Thứ 3
            case 4: return "T4"; // Thứ 4
            case 5: return "T5"; // Thứ 5
            case 6: return "T6"; // Thứ 6
            case 7: return "T7"; // Thứ 7
            default: return "Thứ " + d;
        }
    }

    private String formatTime(int t) {
        // t stored as an integer representing slot id or minutes; if slot id (e.g., 1..10) we show as "Tiết X"; otherwise show minutes HH:MM
        if (t <= 12) return "Tiết " + t; // reasonable default
        int hh = t / 60; int mm = t % 60;
        return String.format("%02d:%02d", hh, mm);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
