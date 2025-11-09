package vn.fpt.academicportal.activities;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import vn.fpt.academicportal.R;
import vn.fpt.academicportal.database.DatabaseHelper;

public class StudentManagementActivity extends AppCompatActivity {

    private static final String TAG = "StudentMgmt";

    private DatabaseHelper db;
    private RecyclerView rv;
    private StudentAdapter adapter;
    private List<vn.fpt.academicportal.models.User> students = new ArrayList<>(); // displayed (filtered)
    private List<vn.fpt.academicportal.models.User> allStudents = new ArrayList<>(); // full list
    private EditText etSearch;
    private TextView tvEmptyStudents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_management);

        // Setup toolbar as action bar with Up button
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Quản lý sinh viên");
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(android.R.drawable.ic_media_previous);
        }

        db = new DatabaseHelper(this);
        rv = findViewById(R.id.rv_students);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter();
        rv.setAdapter(adapter);

        etSearch = findViewById(R.id.et_search);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v -> showCreateDialog());

        loadStudents();
    }

    private void filter(String q) {
        students.clear();
        if (TextUtils.isEmpty(q)) {
            students.addAll(allStudents);
        } else {
            String qq = q.toLowerCase();
            for (vn.fpt.academicportal.models.User u : allStudents) {
                String name = u.name != null ? u.name.toLowerCase() : "";
                String he = u.he != null ? u.he.toLowerCase() : "";
                String email = u.email != null ? u.email.toLowerCase() : "";
                if (name.contains(qq) || he.contains(qq) || email.contains(qq)) {
                    students.add(u);
                }
            }
        }
        adapter.notifyDataSetChanged();
        if (tvEmptyStudents == null) tvEmptyStudents = findViewById(R.id.tv_empty_students);
        if (tvEmptyStudents != null) tvEmptyStudents.setVisibility(students.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private String getFirstAvailableColumn(android.database.Cursor c, String...names) {
        for (String n: names) {
            try {
                int idx = c.getColumnIndexOrThrow(n);
                if (idx != -1) {
                    String val = c.getString(idx);
                    if (val != null && !val.isEmpty()) return val;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    private void loadStudents() {
        allStudents.clear();
        students.clear();
        // query students where role = 'STUDENT'
        android.database.Cursor c = db.getReadableDatabase().query(
                vn.fpt.academicportal.utils.Constants.TABLE_USERS,
                null,
                vn.fpt.academicportal.utils.Constants.COL_USER_ROLE + "=?",
                new String[]{"STUDENT"}, null, null, vn.fpt.academicportal.utils.Constants.COL_USER_NAME + " ASC");
        if (c != null) {
            while (c.moveToNext()) {
                long id = c.getLong(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_ID));
                String email = null;
                try { email = c.getString(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL)); } catch (Exception ignored) {}
                String name = null;
                try { name = c.getString(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_NAME)); } catch (Exception ignored) {}
                String role = null;
                try { role = c.getString(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_ROLE)); } catch (Exception ignored) {}
                int status = 1;
                try { status = c.getInt(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_STATUS)); } catch (Exception ignored) {}

                // Try multiple possible column names for MSSV/he
                String he = getFirstAvailableColumn(c, vn.fpt.academicportal.utils.Constants.COL_USER_HE, "he", "mssv");
                // also try phone
                String phone = getFirstAvailableColumn(c, vn.fpt.academicportal.utils.Constants.COL_USER_PHONE, "phone");

                // debug log to help troubleshoot missing MSSV
                Log.d(TAG, "Loaded user id=" + id + " name='" + name + "' email='" + email + "' he='" + he + "' phone='" + phone + "'");

                // If he is empty, show null so UI will display placeholder
                if (he != null && he.trim().isEmpty()) he = null;

                vn.fpt.academicportal.models.User u = new vn.fpt.academicportal.models.User(id, email, name, role, status, he, phone);
                allStudents.add(u);
            }
            c.close();
        }
        students.addAll(allStudents);
        adapter.notifyDataSetChanged();
        tvEmptyStudents = findViewById(R.id.tv_empty_students);
        if (tvEmptyStudents != null) tvEmptyStudents.setVisibility(students.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showCreateDialog() {
        // Use the shared dialog layout (no internal Create button)
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_user_form, null);
        final EditText email = v.findViewById(R.id.create_email);
        final EditText name = v.findViewById(R.id.create_name);
        final EditText password = v.findViewById(R.id.create_password);
        final EditText he = v.findViewById(R.id.create_he);
        final EditText phone = v.findViewById(R.id.create_phone);
        final Spinner roleSpinner = v.findViewById(R.id.create_role_spinner);
        final Spinner statusSpinner = v.findViewById(R.id.create_status_spinner);

        // setup spinners like CreateUserActivity
        roleSpinner.setAdapter(buildSpinnerAdapter(new String[]{"STUDENT", "LECTURER"}));
        roleSpinner.setSelection(0);

        statusSpinner.setAdapter(buildSpinnerAdapter(new String[]{"Active", "Disabled"}));
        statusSpinner.setSelection(0);

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle("Create Student")
                .setView(v)
                .setPositiveButton("Create", (dialog, which) -> {
                    String e = email.getText().toString().trim();
                    String n = name.getText().toString().trim();
                    String p = password.getText().toString();
                    String heCode = he.getText().toString().trim();
                    String ph = phone.getText().toString().trim();
                    String role = (String) roleSpinner.getSelectedItem();
                    int status = "Active".equals(statusSpinner.getSelectedItem().toString()) ? 1 : 0;
                    if (TextUtils.isEmpty(e) || TextUtils.isEmpty(n) || TextUtils.isEmpty(p)) {
                        Toast.makeText(this, "Please fill email, name and password", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (db.isEmailOrHeExists(e, heCode)) {
                        Toast.makeText(this, "Email or HE exists", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    long id = db.insertUserWithPassword(e, n, role, p, heCode.isEmpty() ? null : heCode, ph.isEmpty() ? null : ph, status);
                    if (id > 0) {
                        Toast.makeText(this, "Student created", Toast.LENGTH_SHORT).show();
                        loadStudents();
                    } else {
                        Toast.makeText(this, "Failed to create student", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
        dlg.show();
    }

    private void showEditDialog(vn.fpt.academicportal.models.User user) {
        // Use the shared dialog layout for editing
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_user_form, null);
        final EditText email = v.findViewById(R.id.create_email);
        final EditText name = v.findViewById(R.id.create_name);
        final EditText password = v.findViewById(R.id.create_password);
        final EditText he = v.findViewById(R.id.create_he);
        final EditText phone = v.findViewById(R.id.create_phone);
        final Spinner roleSpinner = v.findViewById(R.id.create_role_spinner);
        final Spinner statusSpinner = v.findViewById(R.id.create_status_spinner);

        // setup spinners
        roleSpinner.setAdapter(buildSpinnerAdapter(new String[]{"STUDENT", "LECTURER"}));

        statusSpinner.setAdapter(buildSpinnerAdapter(new String[]{"Active", "Disabled"}));

        email.setText(user.email);
        name.setText(user.name);
        if (user.he != null) he.setText(user.he);
        if (user.phone != null) phone.setText(user.phone);

        // set spinner selection based on user
        if (user.role != null) {
            int pos = "STUDENT".equalsIgnoreCase(user.role) ? 0 : 1;
            roleSpinner.setSelection(pos);
        }
        int statusPos = user.status == 1 ? 0 : 1;
        statusSpinner.setSelection(statusPos);

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle("Edit Student")
                .setView(v)
                .setPositiveButton("Save", (dialog, which) -> {
                    String e = email.getText().toString().trim();
                    String n = name.getText().toString().trim();
                    String p = password.getText().toString();
                    String heCode = he.getText().toString().trim();
                    String ph = phone.getText().toString().trim();
                    String role = (String) roleSpinner.getSelectedItem();
                    int status = "Active".equals(statusSpinner.getSelectedItem().toString()) ? 1 : 0;
                    if (TextUtils.isEmpty(e) || TextUtils.isEmpty(n)) {
                        Toast.makeText(this, "Please fill email and name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // update
                    android.content.ContentValues cv = new android.content.ContentValues();
                    cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL, e);
                    cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_NAME, n);
                    if (!TextUtils.isEmpty(p)) cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_PASSWORD, p);
                    cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_HE, heCode);
                    cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_PHONE, ph);
                    cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_ROLE, role);
                    cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_STATUS, status);
                    int res = db.getWritableDatabase().update(vn.fpt.academicportal.utils.Constants.TABLE_USERS, cv, vn.fpt.academicportal.utils.Constants.COL_USER_ID + "=?", new String[]{String.valueOf(user.id)});
                    if (res > 0) {
                        Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
                        loadStudents();
                    } else {
                        Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
        dlg.show();
    }

    // Helper to build an adapter that forces visible text color inside dialogs
    private ArrayAdapter<String> buildSpinnerAdapter(String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                if (v instanceof TextView) ((TextView) v).setTextColor(Color.BLACK);
                return v;
            }

            @Override
            public View getDropDownView(int position, View convertView, @NonNull ViewGroup parent) {
                View v = super.getDropDownView(position, convertView, parent);
                if (v instanceof TextView) ((TextView) v).setTextColor(Color.BLACK);
                return v;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.Holder> {

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
            return new Holder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            vn.fpt.academicportal.models.User u = students.get(position);
            holder.tvName.setText(u.name != null ? u.name : "");
            String heText = (u.he != null && !u.he.trim().isEmpty()) ? u.he : "—";
            holder.tvHe.setText(heText);
            holder.tvHe.setVisibility(View.VISIBLE);
            holder.btnEdit.setOnClickListener(v -> showEditDialog(u));
            holder.btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(StudentManagementActivity.this)
                        .setTitle("Delete")
                        .setMessage("Delete this student?")
                        .setPositiveButton("Yes", (d, w) -> {
                            int r = db.getWritableDatabase().delete(vn.fpt.academicportal.utils.Constants.TABLE_USERS, vn.fpt.academicportal.utils.Constants.COL_USER_ID + "=?", new String[]{String.valueOf(u.id)});
                            if (r > 0) {
                                Toast.makeText(StudentManagementActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                                loadStudents();
                            } else {
                                Toast.makeText(StudentManagementActivity.this, "Failed to delete", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() {
            return students.size();
        }

        class Holder extends RecyclerView.ViewHolder {
            TextView tvName;
            TextView tvHe;
            Button btnEdit, btnDelete;

            Holder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tv_student_name);
                tvHe = itemView.findViewById(R.id.tv_student_he);
                btnEdit = itemView.findViewById(R.id.btn_edit);
                btnDelete = itemView.findViewById(R.id.btn_delete);
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
