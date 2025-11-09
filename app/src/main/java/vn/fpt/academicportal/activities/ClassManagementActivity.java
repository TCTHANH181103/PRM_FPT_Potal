package vn.fpt.academicportal.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import vn.fpt.academicportal.R;
import vn.fpt.academicportal.database.DatabaseHelper;

public class ClassManagementActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private RecyclerView rv;
    private final List<vn.fpt.academicportal.models.ClassSection> allClasses = new ArrayList<>();
    private final List<vn.fpt.academicportal.models.ClassSection> classes = new ArrayList<>();
    private ClassAdapter adapter;
    private EditText etSearch;
    private android.widget.TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_class_management);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Quản lý lớp học");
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
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ClassAdapter();
        rv.setAdapter(adapter);

        etSearch = findViewById(R.id.et_search_class);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterClasses(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        tvEmpty = findViewById(R.id.tv_empty_classes);

        FloatingActionButton fab = findViewById(R.id.fab_add);
        if (fab != null) {
            fab.setOnClickListener(v -> showAddDialog());
        }

        try {
            loadClasses();
        } catch (Exception e) {
            android.util.Log.e("ClassManagement", "Error in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi khi khởi tạo màn hình", Toast.LENGTH_SHORT).show();
        }
    }

    private String getSubjectName(String code) {
        if (code == null || code.isEmpty()) return null;
        try {
            android.database.Cursor c = db.getReadableDatabase().query(vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS,
                    null, vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE + "=?", new String[]{code}, null, null, null);
            if (c != null) {
                try {
                    if (c.moveToFirst()) {
                        try {
                            int nameIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_NAME);
                            if (!c.isNull(nameIndex)) {
                                return c.getString(nameIndex);
                            }
                        } catch (Exception e) {
                            android.util.Log.e("ClassManagement", "Error getting subject name: " + e.getMessage());
                        }
                    }
                } finally {
                    c.close();
                }
            }
        } catch (Exception e) {
            android.util.Log.e("ClassManagement", "Error querying subject: " + e.getMessage());
        }
        return null;
    }

    private void loadClasses() {
        allClasses.clear();
        classes.clear();
        
        try {
            android.database.Cursor c = db.getReadableDatabase().query(vn.fpt.academicportal.utils.Constants.TABLE_CLASSES,
                    null, null, null, null, null, vn.fpt.academicportal.utils.Constants.COL_CLASS_CODE + " ASC");
            if (c != null) {
                try {
                    while (c.moveToNext()) {
                        try {
                            long id = c.getLong(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_CLASS_ID));
                            String code = "";
                            String subjectCode = "";
                            String semester = "";
                            int capacity = 0;
                            String status = null;
                            
                            try {
                                int codeIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_CLASS_CODE);
                                if (!c.isNull(codeIndex)) {
                                    code = c.getString(codeIndex);
                                }
                            } catch (Exception e) {
                                android.util.Log.e("ClassManagement", "Error getting class code: " + e.getMessage());
                                continue;
                            }
                            
                            try {
                                int subjIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_CLASS_SUBJECT);
                                if (!c.isNull(subjIndex)) {
                                    subjectCode = c.getString(subjIndex);
                                }
                            } catch (Exception e) {
                                android.util.Log.e("ClassManagement", "Error getting subject code: " + e.getMessage());
                            }
                            
                            try {
                                int semIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_CLASS_SEMESTER);
                                if (!c.isNull(semIndex)) {
                                    semester = c.getString(semIndex);
                                }
                            } catch (Exception e) {
                                android.util.Log.e("ClassManagement", "Error getting semester: " + e.getMessage());
                            }
                            
                            try {
                                int capIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_CLASS_CAPACITY);
                                if (!c.isNull(capIndex)) {
                                    capacity = c.getInt(capIndex);
                                }
                            } catch (Exception e) {
                                android.util.Log.e("ClassManagement", "Error getting capacity: " + e.getMessage());
                            }
                            
                            try {
                                int statusIndex = c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_CLASS_STATUS);
                                if (!c.isNull(statusIndex)) {
                                    status = c.getString(statusIndex);
                                }
                            } catch (Exception ignored) {}
                            
                            String subjName = getSubjectName(subjectCode);
                            vn.fpt.academicportal.models.ClassSection cs = new vn.fpt.academicportal.models.ClassSection(id, code, subjectCode, subjName, semester, capacity, status);
                            
                            try {
                                String assigned = db.getAssignedLecturerNames(id);
                                cs.assignedLecturers = assigned;
                            } catch (Exception e) {
                                android.util.Log.e("ClassManagement", "Error getting assigned lecturers: " + e.getMessage());
                                cs.assignedLecturers = null;
                            }
                            
                            allClasses.add(cs);
                        } catch (Exception e) {
                            android.util.Log.e("ClassManagement", "Error parsing class row: " + e.getMessage(), e);
                        }
                    }
                } finally {
                    c.close();
                }
            }
        } catch (Exception e) {
            android.util.Log.e("ClassManagement", "Error loading classes: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi khi tải danh sách lớp học", Toast.LENGTH_SHORT).show();
        }
        
        // initially show all
        classes.addAll(allClasses);
        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void filterClasses(String q) {
        classes.clear();
        if (q == null || q.trim().isEmpty()) {
            classes.addAll(allClasses);
        } else {
            String qq = q.toLowerCase();
            for (vn.fpt.academicportal.models.ClassSection cs : allClasses) {
                String code = cs.code != null ? cs.code.toLowerCase() : "";
                String subj = cs.subjectCode != null ? cs.subjectCode.toLowerCase() : "";
                String subjName = cs.subjectName != null ? cs.subjectName.toLowerCase() : "";
                if (code.contains(qq) || subj.contains(qq) || subjName.contains(qq)) classes.add(cs);
            }
        }
        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (tvEmpty != null) tvEmpty.setVisibility(classes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showAddDialog() {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_class_form, null);
        EditText etCode = v.findViewById(R.id.class_code);
        Spinner spinnerSub = v.findViewById(R.id.spinner_subject);
        EditText etSemester = v.findViewById(R.id.class_semester);
        EditText etCapacity = v.findViewById(R.id.class_capacity);

        // load subjects into spinner
        List<String> subjCodes = new ArrayList<>();
        android.database.Cursor sc = db.getReadableDatabase().query(vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS, null, null, null, null, null, vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE + " ASC");
        if (sc != null) {
            while (sc.moveToNext()) {
                String code = sc.getString(sc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE));
                String name = sc.getString(sc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_NAME));
                subjCodes.add(code + " - " + name);
            }
            sc.close();
        }
        if (subjCodes.isEmpty()) {
            Toast.makeText(this, getString(R.string.no_subjects_yet), Toast.LENGTH_SHORT).show();
            return;
        }
        ArrayAdapter<String> sa = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subjCodes);
        sa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSub.setAdapter(sa);

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.create_class_title))
                .setView(v)
                .setPositiveButton(getString(R.string.btn_create), (dialog, which) -> {
                    String classCode = etCode.getText().toString().trim();
                    String subjSel = (String) spinnerSub.getSelectedItem();
                    String subjectCode = null;
                    if (subjSel != null) {
                        subjectCode = subjSel.split(" - ")[0];
                    }
                    String semester = etSemester.getText().toString().trim();
                    int capacity = 0;
                    try { capacity = Integer.parseInt(etCapacity.getText().toString().trim()); } catch (Exception ignored) {}

                    if (classCode.isEmpty() || subjectCode == null || semester.isEmpty() || capacity <= 0) {
                        Toast.makeText(this, getString(R.string.err_fill_all), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // capacity bounds enforced by DatabaseHelper but show friendly message
                    if (capacity < vn.fpt.academicportal.utils.Constants.CLASS_MIN_CAPACITY) {
                        Toast.makeText(this, String.format(getString(R.string.min_capacity_msg), vn.fpt.academicportal.utils.Constants.CLASS_MIN_CAPACITY), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (capacity > vn.fpt.academicportal.utils.Constants.CLASS_MAX_CAPACITY) {
                        Toast.makeText(this, String.format(getString(R.string.max_capacity_msg), vn.fpt.academicportal.utils.Constants.CLASS_MAX_CAPACITY), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    long id = db.insertClassSection(classCode, subjectCode, semester, capacity);
                    if (id > 0) {
                        Toast.makeText(this, getString(R.string.msg_class_created), Toast.LENGTH_SHORT).show();
                        loadClasses();
                    } else {
                        Toast.makeText(this, getString(R.string.msg_class_create_failed), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .create();
        dlg.show();
    }

    private void showDetailsDialog(vn.fpt.academicportal.models.ClassSection cs) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_class_details, null);
        android.widget.TextView tvCode = v.findViewById(R.id.det_code);
        android.widget.TextView tvSubject = v.findViewById(R.id.det_subject);
        android.widget.TextView tvSemester = v.findViewById(R.id.det_semester);
        android.widget.TextView tvCapacity = v.findViewById(R.id.det_capacity);
        android.widget.TextView tvStatus = v.findViewById(R.id.det_status);
        android.widget.TextView tvLect = v.findViewById(R.id.det_lecturers);

        tvCode.setText(cs.code);
        tvSubject.setText(cs.subjectCode + " - " + (cs.subjectName != null ? cs.subjectName : ""));
        tvSemester.setText(getString(R.string.header_semester) + ": " + cs.semester);
        tvCapacity.setText(getString(R.string.header_capacity) + ": " + cs.capacity);
        tvStatus.setText(getString(R.string.header_status) + ": " + (cs.status != null ? cs.status : getString(R.string.open_status)));
        tvLect.setText("Assigned: " + (cs.assignedLecturers != null ? cs.assignedLecturers : "-"));

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setView(v)
                .create();

        // Update capacity display to show current enrolled count as "Sĩ số: enrolled / capacity"
        int currentEnrolled = db.getEnrollmentCount(cs.id);
        tvCapacity.setText("Sĩ số: " + currentEnrolled + " / " + cs.capacity);

        v.findViewById(R.id.btn_detail_assign).setOnClickListener(x -> {
            dlg.dismiss();
            showAssignDialog(cs);
        });


        v.findViewById(R.id.btn_detail_schedule).setOnClickListener(x -> {
            dlg.dismiss();
            showScheduleDialog(cs);
        });
        v.findViewById(R.id.btn_detail_enroll).setOnClickListener(x -> {
            dlg.dismiss();
            showEnrollDialog(cs);
        });

        v.findViewById(R.id.btn_detail_view_students).setOnClickListener(x -> {
            dlg.dismiss();
            showStudentsInClassDialog(cs);
        });

        dlg.show();
    }

    // Show students enrolled in a class
    private void showStudentsInClassDialog(vn.fpt.academicportal.models.ClassSection cs) {
        // query enrolled students joined with users (include id for unenroll)
        android.database.sqlite.SQLiteDatabase rdb = db.getReadableDatabase();
        String query = "SELECT u." + vn.fpt.academicportal.utils.Constants.COL_USER_ID + ", u." + vn.fpt.academicportal.utils.Constants.COL_USER_NAME + ", u." + vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + " FROM class_enrollments e JOIN " + vn.fpt.academicportal.utils.Constants.TABLE_USERS + " u ON e.student_id=u." + vn.fpt.academicportal.utils.Constants.COL_USER_ID + " WHERE e.class_id=? ORDER BY u." + vn.fpt.academicportal.utils.Constants.COL_USER_NAME + " ASC";
        android.database.Cursor c = rdb.rawQuery(query, new String[]{String.valueOf(cs.id)});
        List<String> items = new ArrayList<>();
        final List<Long> studentIds = new ArrayList<>();
        if (c != null) {
            while (c.moveToNext()) {
                long sid = c.getLong(0);
                String name = c.getString(1);
                String email = c.getString(2);
                studentIds.add(sid);
                items.add(name + " (" + email + ")");
            }
            c.close();
        }
        if (items.isEmpty()) {
            Toast.makeText(this, "No students enrolled", Toast.LENGTH_SHORT).show();
            return;
        }
        // Use a vertical container with a header that shows current enrolled count and the ListView
        android.widget.LinearLayout container = new android.widget.LinearLayout(this);
        container.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = (int) (8 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad, pad, pad);

        android.widget.TextView tvInfo = new android.widget.TextView(this);
        int currentEnrolled = 0;
        try { currentEnrolled = db.getEnrollmentCount(cs.id); } catch (Exception ignored) {}
        tvInfo.setText("Sĩ số: " + currentEnrolled + " / " + cs.capacity);
        tvInfo.setPadding(0, 0, 0, pad);
        container.addView(tvInfo);

        android.widget.ArrayAdapter<String> aa = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, items);
        android.widget.ListView lv = new android.widget.ListView(this);
        lv.setAdapter(aa);
        lv.setChoiceMode(android.widget.ListView.CHOICE_MODE_MULTIPLE);
        container.addView(lv, new android.widget.LinearLayout.LayoutParams(android.widget.LinearLayout.LayoutParams.MATCH_PARENT, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        // long-press to unenroll a single student (keeps previous behavior)
        lv.setOnItemLongClickListener((parent, view, position, id) -> {
            long sid = studentIds.get(position);
            String label = items.get(position);
            int r = db.unenrollStudent(cs.id, sid);
            if (r > 0) {
                studentIds.remove(position);
                items.remove(position);
                aa.notifyDataSetChanged();
                loadClasses();

                View root = findViewById(android.R.id.content);
                final List<Long> removedIds = new ArrayList<>();
                final List<String> removedLabels = new ArrayList<>();
                removedIds.add(sid);
                removedLabels.add(label);

                Snackbar.make(root, "Removed " + label, Snackbar.LENGTH_LONG)
                        .setAction("Undo", v -> {
                            long rr = db.enrollStudent(cs.id, sid);
                            if (rr > 0) {
                                Toast.makeText(ClassManagementActivity.this, "Undo successful", Toast.LENGTH_SHORT).show();
                                // re-add locally and refresh
                                studentIds.add(position, sid);
                                items.add(position, label);
                                aa.notifyDataSetChanged();
                                loadClasses();
                                // update header
                                int en = db.getEnrollmentCount(cs.id);
                                tvInfo.setText("Sĩ số: " + en + " / " + cs.capacity);
                            } else {
                                Toast.makeText(ClassManagementActivity.this, "Undo failed", Toast.LENGTH_SHORT).show();
                            }
                        }).show();
            } else {
                Toast.makeText(ClassManagementActivity.this, "Failed to remove student", Toast.LENGTH_SHORT).show();
            }
            return true;
        });

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle("Students in " + cs.code)
                .setView(container)
                .setPositiveButton("Unenroll selected", (dialog, which) -> {
                    android.util.SparseBooleanArray checked = lv.getCheckedItemPositions();
                    if (checked == null || checked.size() == 0) {
                        Toast.makeText(ClassManagementActivity.this, "No student selected", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    final List<Long> removed = new ArrayList<>();
                    final List<String> removedLbl = new ArrayList<>();
                    // iterate backwards so removals don't shift positions incorrectly
                    for (int i = lv.getCount() - 1; i >= 0; i--) {
                        if (checked.get(i)) {
                            long sid = studentIds.get(i);
                            String label = items.get(i);
                            int res = db.unenrollStudent(cs.id, sid);
                            if (res > 0) {
                                removed.add(sid);
                                removedLbl.add(label);
                                studentIds.remove(i);
                                items.remove(i);
                            }
                        }
                    }
                    aa.notifyDataSetChanged();
                    loadClasses();
                    View root = findViewById(android.R.id.content);
                    if (!removed.isEmpty()) {
                        Snackbar.make(root, "Removed " + removed.size() + " student(s)", Snackbar.LENGTH_LONG)
                                .setAction("Undo", v -> {
                                    // try to re-enroll all removed
                                    int success = 0;
                                    for (int k = 0; k < removed.size(); k++) {
                                        long sid = removed.get(k);
                                        long rr = db.enrollStudent(cs.id, sid);
                                        if (rr > 0) success++;
                                    }
                                    if (success > 0) Toast.makeText(ClassManagementActivity.this, "Undo successful", Toast.LENGTH_SHORT).show();
                                    else Toast.makeText(ClassManagementActivity.this, "Undo failed", Toast.LENGTH_SHORT).show();
                                    loadClasses();
                                }).show();
                    } else {
                        Toast.makeText(ClassManagementActivity.this, "No student was removed", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Close", null)
                .create();
        dlg.show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Minimal adapter to display class list
    private class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.Holder> {

        @Override
        public Holder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_class, parent, false);
            return new Holder(v);
        }

        @Override
        public void onBindViewHolder(Holder holder, int position) {
            vn.fpt.academicportal.models.ClassSection cs = classes.get(position);
            // safe null checks
            if (holder.tvCode != null) holder.tvCode.setText(cs.code);
            String subjDisplay = cs.subjectName != null ? (cs.subjectCode + " - " + cs.subjectName) : cs.subjectCode;
            // display enrolled / capacity appended to subject (avoid referencing missing layout ids)
            int enrolled = 0;
            try { enrolled = db.getEnrollmentCount(cs.id); } catch (Exception ignored) {}
            String subjWithSize = subjDisplay + " — Sĩ số: " + enrolled + " / " + cs.capacity;
            if (holder.tvSubject != null) holder.tvSubject.setText(subjWithSize);

            // Edit button
            if (holder.btnEdit != null) holder.btnEdit.setOnClickListener(v -> showEditDialog(cs));

            // Delete button
            if (holder.btnDelete != null) holder.btnDelete.setOnClickListener(v -> {
                new android.app.AlertDialog.Builder(ClassManagementActivity.this)
                        .setTitle(getString(R.string.delete_class_title))
                        .setMessage(String.format(getString(R.string.delete_class_confirm), cs.code))
                        .setPositiveButton(getString(R.string.btn_delete), (d, w) -> {
                            int r = db.deleteClassSection(cs.id);
                            if (r > 0) {
                                Toast.makeText(ClassManagementActivity.this, getString(R.string.msg_deleted), Toast.LENGTH_SHORT).show();
                                loadClasses();
                            } else {
                                Toast.makeText(ClassManagementActivity.this, getString(R.string.msg_cannot_delete), Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton(getString(R.string.btn_cancel), null)
                        .show();
            });

            // Assign button
            if (holder.btnAssign != null) holder.btnAssign.setOnClickListener(v -> showAssignDialog(cs));

            // open details on row click
            holder.itemView.setOnClickListener(v -> showDetailsDialog(cs));
        }

        @Override
        public int getItemCount() { return classes.size(); }

        class Holder extends RecyclerView.ViewHolder {
            android.widget.TextView tvCode, tvSubject;
            android.widget.ImageButton btnAssign, btnEdit, btnDelete;
            Holder(android.view.View itemView) {
                super(itemView);
                tvCode = itemView.findViewById(R.id.tv_class_code);
                tvSubject = itemView.findViewById(R.id.tv_class_subject);
                btnAssign = itemView.findViewById(R.id.btn_assign);
                btnEdit = itemView.findViewById(R.id.btn_edit);
                btnDelete = itemView.findViewById(R.id.btn_delete);
            }
        }
    }

    // Show edit dialog prefilled for a class section
    private void showEditDialog(vn.fpt.academicportal.models.ClassSection cs) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_class_form, null);
        EditText etCode = v.findViewById(R.id.class_code);
        Spinner spinnerSub = v.findViewById(R.id.spinner_subject);
        EditText etSemester = v.findViewById(R.id.class_semester);
        EditText etCapacity = v.findViewById(R.id.class_capacity);

        // load subjects into spinner and select current
        List<String> subjCodes = new ArrayList<>();
        int selectedIndex = 0;
        android.database.Cursor sc = db.getReadableDatabase().query(vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS, null, null, null, null, null, vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE + " ASC");
        if (sc != null) {
            int idx = 0;
            while (sc.moveToNext()) {
                String code = sc.getString(sc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE));
                String name = sc.getString(sc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_NAME));
                subjCodes.add(code + " - " + name);
                if (code.equals(cs.subjectCode)) selectedIndex = idx;
                idx++;
            }
            sc.close();
        }
        if (subjCodes.isEmpty()) {
            Toast.makeText(this, getString(R.string.no_subjects_yet), Toast.LENGTH_SHORT).show();
            return;
        }
        ArrayAdapter<String> sa = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subjCodes);
        sa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSub.setAdapter(sa);
        spinnerSub.setSelection(selectedIndex);

        // prefill fields
        etCode.setText(cs.code);
        etSemester.setText(cs.semester);
        etCapacity.setText(String.valueOf(cs.capacity));

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.edit_class_title))
                .setView(v)
                .setPositiveButton(getString(R.string.btn_save), (dialog, which) -> {
                    String classCode = etCode.getText().toString().trim();
                    String subjSel = (String) spinnerSub.getSelectedItem();
                    String subjectCode = null;
                    if (subjSel != null) subjectCode = subjSel.split(" - ")[0];
                    String semester = etSemester.getText().toString().trim();
                    int capacity = 0;
                    try { capacity = Integer.parseInt(etCapacity.getText().toString().trim()); } catch (Exception ignored) {}

                    if (classCode.isEmpty() || subjectCode == null || semester.isEmpty() || capacity <= 0) {
                        Toast.makeText(this, getString(R.string.err_fill_all), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (capacity < vn.fpt.academicportal.utils.Constants.CLASS_MIN_CAPACITY) {
                        Toast.makeText(this, String.format(getString(R.string.min_capacity_msg), vn.fpt.academicportal.utils.Constants.CLASS_MIN_CAPACITY), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (capacity > vn.fpt.academicportal.utils.Constants.CLASS_MAX_CAPACITY) {
                        Toast.makeText(this, String.format(getString(R.string.max_capacity_msg), vn.fpt.academicportal.utils.Constants.CLASS_MAX_CAPACITY), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int r = db.updateClassSection(cs.id, classCode, subjectCode, semester, capacity);
                    if (r > 0) {
                        Toast.makeText(this, getString(R.string.msg_updated), Toast.LENGTH_SHORT).show();
                        loadClasses();
                    } else {
                        Toast.makeText(this, getString(R.string.msg_update_failed), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .create();
        dlg.show();
    }

    private void showAssignDialog(vn.fpt.academicportal.models.ClassSection cs) {
        // load lecturers
        android.database.Cursor lc = db.getAllLecturers();
        final List<Long> lecturerIds = new ArrayList<>();
        final List<String> lecturerNames = new ArrayList<>();
        if (lc != null) {
            while (lc.moveToNext()) {
                long id = lc.getLong(lc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_ID));
                String name = lc.getString(lc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_NAME));
                lecturerIds.add(id);
                lecturerNames.add(name);
            }
            lc.close();
        }
        if (lecturerIds.isEmpty()) {
            Toast.makeText(this, "No lecturers available", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean[] checked = new boolean[lecturerIds.size()];
        List<Long> assigned = db.getAssignedLecturerIds(cs.id);
        for (int i = 0; i < lecturerIds.size(); i++) {
            checked[i] = assigned.contains(lecturerIds.get(i));
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Assign Lecturer(s)")
                .setMultiChoiceItems(lecturerNames.toArray(new String[0]), checked, (dialog, which, isChecked) -> {
                    checked[which] = isChecked;
                })
                .setPositiveButton("Save", (dialog, which) -> {
                    // apply assignments: for each lecturer, if checked and not assigned -> assign; if unchecked and assigned -> unassign
                    for (int i = 0; i < lecturerIds.size(); i++) {
                        long lid = lecturerIds.get(i);
                        boolean should = checked[i];
                        boolean isAssigned = assigned.contains(lid);
                        if (should && !isAssigned) {
                            long res = db.assignLecturerToClass(cs.id, lid);
                            if (res <= 0) {
                                Toast.makeText(this, "Failed to assign " + lecturerNames.get(i) + " (conflict or error)", Toast.LENGTH_LONG).show();
                            }
                        } else if (!should && isAssigned) {
                            int r = db.unassignLecturerFromClass(cs.id, lid);
                            if (r <= 0) {
                                Toast.makeText(this, "Failed to remove " + lecturerNames.get(i), Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                    loadClasses();
                })
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show();
    }

    // Show schedule dialog for a class: list existing slots, allow add/delete
    private void showScheduleDialog(vn.fpt.academicportal.models.ClassSection cs) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_schedule, null);
        android.widget.TextView title = v.findViewById(R.id.sch_title);
        android.widget.ListView lv = v.findViewById(R.id.lv_schedule);
        title.setText("Schedule: " + cs.code);

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setView(v)
                .create();

        // load timetable entries
        android.database.Cursor tc = db.getTimetableForClass(cs.id);
        final List<String> items = new ArrayList<>();
        final List<Long> ttIds = new ArrayList<>();
        if (tc != null) {
            while (tc.moveToNext()) {
                long tid = tc.getLong(tc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ID));
                int day = tc.getInt(tc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_DAY));
                int st = tc.getInt(tc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_START));
                int ed = tc.getInt(tc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_END));
                String room = tc.getString(tc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_ROOM));
                int ws = 1; int we = 1;
                try { ws = tc.getInt(tc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_START)); } catch (Exception ignored) {}
                try { we = tc.getInt(tc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_TIMETABLE_WEEK_END)); } catch (Exception ignored) {}
                String s = String.format("%d: periods %d-%d, room %s (w%d-w%d)", day, st, ed, room, ws, we);
                items.add(s);
                ttIds.add(tid);
            }
            tc.close();
        }
        ArrayAdapter<String> aa = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        lv.setAdapter(aa);

        // long-click to delete a slot
        lv.setOnItemLongClickListener((parent, view1, position, id) -> {
            new AlertDialog.Builder(ClassManagementActivity.this)
                    .setTitle("Delete slot")
                    .setMessage("Delete this timetable slot?")
                    .setPositiveButton("Delete", (d, w) -> {
                        long tid = ttIds.get(position);
                        int r = db.deleteTimetableEntry(tid);
                        if (r > 0) {
                            Toast.makeText(ClassManagementActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                            dlg.dismiss();
                            showScheduleDialog(cs);
                        } else {
                            Toast.makeText(ClassManagementActivity.this, "Failed to delete", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });

        v.findViewById(R.id.btn_add_slot).setOnClickListener(x -> {
            dlg.dismiss();
            showAddTimetableDialog(cs);
        });
        v.findViewById(R.id.btn_close_schedule).setOnClickListener(x -> dlg.dismiss());

        dlg.show();
    }

    // Show form to add timetable entry
    private void showAddTimetableDialog(vn.fpt.academicportal.models.ClassSection cs) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_timetable_form, null);
        EditText etRoom = v.findViewById(R.id.et_room);
        Spinner spinnerDay = v.findViewById(R.id.spinner_day);
        EditText etStart = v.findViewById(R.id.et_start);
        EditText etEnd = v.findViewById(R.id.et_end);
        EditText etWeekStart = v.findViewById(R.id.et_week_start);
        EditText etWeekEnd = v.findViewById(R.id.et_week_end);

        // populate days
        String[] days = new String[]{"Thứ 2","Thứ 3","Thứ 4","Thứ 5","Thứ 6","Thứ 7","Chủ nhật"};
        ArrayAdapter<String> da = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, days);
        da.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDay.setAdapter(da);

        android.widget.Button btnSelectDate = v.findViewById(R.id.btn_select_start_date);
        final long[] selectedStartDate = {0};
        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
        
        android.widget.TextView tvDateLabel = v.findViewById(R.id.tv_date_label);
        if (tvDateLabel == null) {
            android.util.Log.w("ClassManagement", "tv_date_label not found, creating dynamically");
        }
        
        // Update label when day changes
        spinnerDay.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String dayName = days[position];
                if (tvDateLabel != null) {
                    tvDateLabel.setText("Chọn ngày " + dayName + " đầu tiên của học kỳ:");
                }
                btnSelectDate.setText("Chọn ngày");
                selectedStartDate[0] = 0;
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        
        btnSelectDate.setOnClickListener(view -> {
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            if (selectedStartDate[0] > 0) {
                calendar.setTimeInMillis(selectedStartDate[0]);
            }
            new android.app.DatePickerDialog(this, (datePicker, year, month, dayOfMonth) -> {
                calendar.set(year, month, dayOfMonth);
                int selectedDay = spinnerDay.getSelectedItemPosition() + 1;
                int currentDayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK);
                int currentDay = (currentDayOfWeek == java.util.Calendar.SUNDAY) ? 7 : currentDayOfWeek - 1;
                
                // Adjust to the selected day of week
                // If the selected date is the same day, keep it
                // Otherwise, find the nearest occurrence of the target day
                if (currentDay != selectedDay) {
                    int daysDifference = selectedDay - currentDay;
                    if (daysDifference < 0) {
                        daysDifference += 7;
                    }
                    calendar.add(java.util.Calendar.DAY_OF_MONTH, daysDifference);
                }
                
                selectedStartDate[0] = calendar.getTimeInMillis();
                btnSelectDate.setText(dateFormat.format(calendar.getTime()));
            }, calendar.get(java.util.Calendar.YEAR), calendar.get(java.util.Calendar.MONTH), calendar.get(java.util.Calendar.DAY_OF_MONTH)).show();
        });

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle("Thêm lịch học")
                .setView(v)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String room = etRoom.getText().toString().trim();
                    int day = spinnerDay.getSelectedItemPosition() + 1; // 1..7
                    int st = 0; int ed = 0; int ws = 1; int we = 1;
                    try { st = Integer.parseInt(etStart.getText().toString().trim()); } catch (Exception ignored) {}
                    try { ed = Integer.parseInt(etEnd.getText().toString().trim()); } catch (Exception ignored) {}
                    try { ws = Integer.parseInt(etWeekStart.getText().toString().trim()); } catch (Exception ignored) {}
                    try { we = Integer.parseInt(etWeekEnd.getText().toString().trim()); } catch (Exception ignored) {}
                    if (room.isEmpty() || st <= 0 || ed < st) {
                        Toast.makeText(this, "Vui lòng điền đầy đủ phòng và thời gian", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (selectedStartDate[0] == 0) {
                        Toast.makeText(this, "Vui lòng chọn ngày bắt đầu học kỳ", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    // selectedStartDate is already adjusted to the correct day of week by the DatePicker listener
                    // Just ensure it's set to midnight for consistency
                    java.util.Calendar cal = java.util.Calendar.getInstance();
                    cal.setTimeInMillis(selectedStartDate[0]);
                    cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
                    cal.set(java.util.Calendar.MINUTE, 0);
                    cal.set(java.util.Calendar.SECOND, 0);
                    cal.set(java.util.Calendar.MILLISECOND, 0);
                    long firstClassDate = cal.getTimeInMillis();
                    
                    long res = db.insertTimetableEntry(cs.id, day, st, ed, room, ws, we, firstClassDate);
                    if (res > 0) {
                        Toast.makeText(this, "Đã thêm lịch học", Toast.LENGTH_SHORT).show();
                        loadClasses();
                    } else {
                        Toast.makeText(this, "Thêm lịch học thất bại (trùng lịch?)", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .create();
        dlg.show();
    }

    // Show enroll dialog: list students, multi-select, enroll
    private void showEnrollDialog(vn.fpt.academicportal.models.ClassSection cs) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_enroll_students, null);
        android.widget.ListView lv = v.findViewById(R.id.lv_students);
        android.widget.TextView title = v.findViewById(R.id.enroll_title);
        android.widget.TextView tvCap = v.findViewById(R.id.tv_capacity_info);
        title.setText("Enroll students to " + cs.code);

        // load capacity/enrolled
        int capacity = cs.capacity;
        int enrolledCount = db.getEnrollmentCount(cs.id);
        int seatsLeft = Math.max(0, capacity - enrolledCount);
        tvCap.setText(String.format("Capacity: %d, Enrolled: %d, Seats left: %d", capacity, enrolledCount, seatsLeft));

        // load students (exclude already enrolled)
        android.database.Cursor sc = db.getAllStudents();
        final List<Long> ids = new ArrayList<>();
        final List<String> labels = new ArrayList<>();
        if (sc != null) {
            while (sc.moveToNext()) {
                long id = sc.getLong(sc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_ID));
                if (db.isStudentEnrolled(cs.id, id)) continue; // skip already enrolled
                String name = sc.getString(sc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_NAME));
                String email = sc.getString(sc.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL));
                ids.add(id);
                labels.add(name + " (" + email + ")");
            }
            sc.close();
        }
        if (ids.isEmpty()) {
            Toast.makeText(this, "No students available to enroll", Toast.LENGTH_SHORT).show();
            return;
        }
        android.widget.ArrayAdapter<String> aa = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, labels);
        lv.setAdapter(aa);
        lv.setChoiceMode(android.widget.ListView.CHOICE_MODE_MULTIPLE);

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setView(v)
                .create();

        v.findViewById(R.id.btn_enroll_save).setOnClickListener(x -> {
            // collect checked
            ArrayList<Long> toEnroll = new ArrayList<>();
            for (int i = 0; i < ids.size(); i++) {
                if (lv.isItemChecked(i)) toEnroll.add(ids.get(i));
            }
            if (toEnroll.isEmpty()) {
                Toast.makeText(this, "No student selected", Toast.LENGTH_SHORT).show();
                return;
            }
            if (toEnroll.size() > seatsLeft) {
                Toast.makeText(this, "Selected more students than available seats (" + seatsLeft + ")", Toast.LENGTH_LONG).show();
                return;
            }
            StringBuilder report = new StringBuilder();
            int success = 0, fail = 0;
            for (Long sid : toEnroll) {
                long r = db.enrollStudent(cs.id, sid);
                if (r > 0) success++; else fail++;
            }
            report.append("Enrolled: ").append(success).append("; Failed: ").append(fail);
            Toast.makeText(this, report.toString(), Toast.LENGTH_LONG).show();
            dlg.dismiss();
            loadClasses();
        });
        v.findViewById(R.id.btn_enroll_cancel).setOnClickListener(x -> dlg.dismiss());

        dlg.show();
    }

}
