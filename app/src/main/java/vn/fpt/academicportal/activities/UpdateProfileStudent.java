package vn.fpt.academicportal.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import vn.fpt.academicportal.R;
import vn.fpt.academicportal.database.DatabaseHelper;

public class SubjectManagementActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private RecyclerView rv;
    private final List<vn.fpt.academicportal.models.Subject> allSubjects = new ArrayList<>();
    private final List<vn.fpt.academicportal.models.Subject> subjects = new ArrayList<>(); // filtered
    private SubjectAdapter adapter;
    private EditText etSearch;
    private TextView tvEmptySubjects;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_management);

        Log.d("SubjectMgmt", "onCreate called");
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Quản lý môn học");
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(android.R.drawable.ic_media_previous);
        }

        db = new DatabaseHelper(this);
        try {
            db.seedSampleData();
            android.util.Log.d("SubjectMgmt", "seedSampleData() called");
        } catch (Exception ex) {
            android.util.Log.e("SubjectMgmt", "seed failed", ex);
        }
        rv = findViewById(R.id.rv_subjects);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubjectAdapter();
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v -> {
            Log.d("SubjectMgmt", "FAB clicked");
            android.widget.Toast.makeText(this, "Opening Add Subject dialog", android.widget.Toast.LENGTH_SHORT).show();
            try {
                showAddDialog();
            } catch (Exception ex) {
                Log.e("SubjectMgmt", "Failed to open add dialog", ex);
                android.widget.Toast.makeText(this, "Error opening dialog: " + ex.getMessage(), android.widget.Toast.LENGTH_LONG).show();
            }
        });

        etSearch = findViewById(R.id.et_search_subject);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterSubjects(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        loadSubjects();
    }

    private void loadSubjects() {
        allSubjects.clear();
        subjects.clear();
        android.database.Cursor c = db.getReadableDatabase().query(
                vn.fpt.academicportal.utils.Constants.TABLE_SUBJECTS,
                null, null, null, null, null, vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE + " ASC");
        if (c != null) {
            while (c.moveToNext()) {
                long id = c.getLong(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_ID));
                String code = c.getString(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CODE));
                String name = c.getString(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_NAME));
                int credit = c.getInt(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_SUBJECT_CREDIT));
                allSubjects.add(new vn.fpt.academicportal.models.Subject(id, code, name, credit));
            }
            c.close();
        }
        // show all initially
        subjects.addAll(allSubjects);
        adapter.notifyDataSetChanged();
        // empty state
        tvEmptySubjects = findViewById(R.id.tv_empty_subjects);
        if (tvEmptySubjects != null) tvEmptySubjects.setVisibility(subjects.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void filterSubjects(String q) {
        subjects.clear();
        if (q == null || q.trim().isEmpty()) {
            subjects.addAll(allSubjects);
        } else {
            String qq = q.toLowerCase();
            for (vn.fpt.academicportal.models.Subject s : allSubjects) {
                String code = s.code != null ? s.code.toLowerCase() : "";
                String name = s.name != null ? s.name.toLowerCase() : "";
                if (code.contains(qq) || name.contains(qq)) subjects.add(s);
            }
        }
        adapter.notifyDataSetChanged();
        if (tvEmptySubjects == null) tvEmptySubjects = findViewById(R.id.tv_empty_subjects);
        if (tvEmptySubjects != null) tvEmptySubjects.setVisibility(subjects.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showAddDialog() {
        View v;
        try {
            v = LayoutInflater.from(this).inflate(R.layout.dialog_subject_form, null);
        } catch (Exception ex) {
            Log.e("SubjectMgmt", "inflate failed", ex);
            Toast.makeText(this, "Failed to inflate dialog layout: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }
        EditText code = v.findViewById(R.id.sub_code);
        EditText name = v.findViewById(R.id.sub_name);
        EditText credit = v.findViewById(R.id.sub_credit);

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle("Add Subject")
                .setView(v)
                .setPositiveButton("Add", (dialog, which) -> {
                    String c = code.getText().toString().trim();
                    String n = name.getText().toString().trim();
                    int cr = 0;
                    try { cr = Integer.parseInt(credit.getText().toString().trim()); } catch (Exception ignored) {}
                    if (TextUtils.isEmpty(c) || TextUtils.isEmpty(n) || cr <= 0) {
                        Toast.makeText(this, "Please fill code, name and credit>0", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    long id = db.insertSubject(c, n, cr);
                    if (id > 0) { Toast.makeText(this, "Subject added", Toast.LENGTH_SHORT).show(); loadSubjects(); }
                    else Toast.makeText(this, "Failed to add (duplicate code?)", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .create();
        try {
            dlg.show();
        } catch (Exception ex) {
            Log.e("SubjectMgmt", "dlg.show failed", ex);
            Toast.makeText(this, "Failed to show dialog: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.Holder> {

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subject, parent, false);
            return new Holder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            vn.fpt.academicportal.models.Subject s = subjects.get(position);
            holder.tvCode.setText(s.code);
            holder.tvName.setText(s.name);
            holder.tvCredit.setText(String.valueOf(s.credit));
            holder.btnEdit.setOnClickListener(v -> showEditDialog(s));
            holder.btnDelete.setOnClickListener(v -> {
                int r = db.deleteSubject(s.code);
                if (r>0) { Toast.makeText(SubjectManagementActivity.this, "Deleted", Toast.LENGTH_SHORT).show(); loadSubjects(); }
                else Toast.makeText(SubjectManagementActivity.this, "Cannot delete subject with existing classes or error", Toast.LENGTH_SHORT).show();
            });
        }

        @Override
        public int getItemCount() { return subjects.size(); }

        class Holder extends RecyclerView.ViewHolder {
            TextView tvCode, tvName, tvCredit;
            ImageButton btnEdit, btnDelete;
            Holder(@NonNull View itemView) {
                super(itemView);
                tvCode = itemView.findViewById(R.id.tv_subject_code);
                tvName = itemView.findViewById(R.id.tv_subject_name);
                tvCredit = itemView.findViewById(R.id.tv_subject_credit);
                btnEdit = itemView.findViewById(R.id.btn_edit);
                btnDelete = itemView.findViewById(R.id.btn_delete);
            }
        }
    }

    private void showEditDialog(vn.fpt.academicportal.models.Subject subject) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_subject_form, null);
        EditText code = v.findViewById(R.id.sub_code);
        EditText name = v.findViewById(R.id.sub_name);
        EditText credit = v.findViewById(R.id.sub_credit);

        // prefill
        code.setText(subject.code);
        code.setEnabled(!db.subjectHasClasses(subject.code)); // disable editing code if classes exist
        name.setText(subject.name);
        credit.setText(String.valueOf(subject.credit));

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle("Edit Subject")
                .setView(v)
                .setPositiveButton("Save", (dialog, which) -> {
                    String c = code.getText().toString().trim();
                    String n = name.getText().toString().trim();
                    int cr = 0;
                    try { cr = Integer.parseInt(credit.getText().toString().trim()); } catch (Exception ignored) {}
                    if (TextUtils.isEmpty(c) || TextUtils.isEmpty(n) || cr <= 0) {
                        Toast.makeText(this, "Please fill code, name and credit>0", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int r = db.updateSubject(c, n, cr);
                    if (r>0) { Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show(); loadSubjects(); }
                    else Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .create();
        dlg.show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_subjects, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_seed) {
            // ask number
            EditText input = new EditText(this);
            input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            input.setHint("Number of subjects to add");
            new AlertDialog.Builder(this)
                    .setTitle("Seed subjects")
                    .setView(input)
                    .setPositiveButton("Seed", (d,w) -> {
                        int n = 0;
                        try { n = Integer.parseInt(input.getText().toString().trim()); } catch (Exception ignored) {}
                        if (n <= 0) { Toast.makeText(this, "Enter positive number", Toast.LENGTH_SHORT).show(); return; }
                        int added = db.seedAdditionalSubjects(n);
                        Toast.makeText(this, "Added " + added + " subjects", Toast.LENGTH_SHORT).show();
                        loadSubjects();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
