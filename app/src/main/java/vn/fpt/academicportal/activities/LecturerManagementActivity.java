package vn.fpt.academicportal.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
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
import vn.fpt.academicportal.models.User;

public class LecturerManagementActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private RecyclerView rv;
    private final List<User> allLecturers = new ArrayList<>(); // full list
    private final List<User> lecturers = new ArrayList<>(); // filtered (displayed)
    private LecturerAdapter adapter;
    private EditText etSearch;
    private TextView tvEmptyLecturers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecturer_management);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Quản lý giảng viên");
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(android.R.drawable.ic_media_previous);
        }

        db = new DatabaseHelper(this);
        rv = findViewById(R.id.rv_lecturers);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LecturerAdapter();
        rv.setAdapter(adapter);

        // Search input (real-time filtering)
        etSearch = findViewById(R.id.et_search_lecturer);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterLecturers(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v -> showAddDialog());

        loadLecturers();
    }

    private void loadLecturers() {
        allLecturers.clear();
        lecturers.clear();
        android.database.Cursor c = db.getReadableDatabase().query(
                vn.fpt.academicportal.utils.Constants.TABLE_USERS,
                null,
                vn.fpt.academicportal.utils.Constants.COL_USER_ROLE + "=?",
                new String[]{"LECTURER"}, null, null, vn.fpt.academicportal.utils.Constants.COL_USER_NAME + " ASC");
        if (c != null) {
            while (c.moveToNext()) {
                long id = c.getLong(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_ID));
                String email = c.getString(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL));
                String name = c.getString(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_NAME));
                String dept = null;
                try { dept = c.getString(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_DEPARTMENT)); } catch (Exception ignored) {}
                int status = 1;
                try { status = c.getInt(c.getColumnIndexOrThrow(vn.fpt.academicportal.utils.Constants.COL_USER_STATUS)); } catch (Exception ignored) {}
                User u = new User(id, email, name, "LECTURER", status, null, null, dept);
                allLecturers.add(u);
            }
            c.close();
        }
        // Initially show all
        lecturers.addAll(allLecturers);
        adapter.notifyDataSetChanged();
        tvEmptyLecturers = findViewById(R.id.tv_empty_lecturers);
        if (tvEmptyLecturers != null) tvEmptyLecturers.setVisibility(lecturers.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // Filter the displayed list by name, email, or department (case-insensitive)
    private void filterLecturers(String q) {
        lecturers.clear();
        if (q == null || q.trim().isEmpty()) {
            lecturers.addAll(allLecturers);
        } else {
            String qq = q.toLowerCase();
            for (User u : allLecturers) {
                String name = u.name != null ? u.name.toLowerCase() : "";
                String email = u.email != null ? u.email.toLowerCase() : "";
                String dept = u.department != null ? u.department.toLowerCase() : "";
                if (name.contains(qq) || email.contains(qq) || dept.contains(qq)) {
                    lecturers.add(u);
                }
            }
        }
        adapter.notifyDataSetChanged();
        if (tvEmptyLecturers == null) tvEmptyLecturers = findViewById(R.id.tv_empty_lecturers);
        if (tvEmptyLecturers != null) tvEmptyLecturers.setVisibility(lecturers.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showAddDialog() {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_lecturer_form, null);
        EditText name = v.findViewById(R.id.lec_name);
        EditText email = v.findViewById(R.id.lec_email);
        EditText dept = v.findViewById(R.id.lec_department);
        EditText password = v.findViewById(R.id.lec_password);
        EditText confirmPassword = v.findViewById(R.id.lec_confirm_password);
        Spinner status = v.findViewById(R.id.lec_status_spinner);

        password.setVisibility(View.VISIBLE);
        confirmPassword.setVisibility(View.VISIBLE);
        
        status.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, new String[]{"Hoạt động","Vô hiệu hóa"}));

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle("Thêm giảng viên")
                .setView(v)
                .setPositiveButton("Thêm", null)
                .setNegativeButton("Hủy", null)
                .create();
        
        dlg.setOnShowListener(dialog -> {
            dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                String nm = name.getText().toString().trim();
                String em = email.getText().toString().trim();
                String dp = dept.getText().toString().trim();
                String pwd = password.getText().toString();
                String confirmPwd = confirmPassword.getText().toString();
                int st = "Hoạt động".equals(status.getSelectedItem()) ? 1 : 0;
                
                if (TextUtils.isEmpty(em)) {
                    email.setError("Email là bắt buộc");
                    email.requestFocus();
                    return;
                }
                
                if (TextUtils.isEmpty(pwd)) {
                    password.setError("Mật khẩu là bắt buộc");
                    password.requestFocus();
                    return;
                }
                
                if (pwd.length() < 6) {
                    password.setError("Mật khẩu phải có ít nhất 6 ký tự");
                    password.requestFocus();
                    return;
                }
                
                if (TextUtils.isEmpty(confirmPwd)) {
                    confirmPassword.setError("Vui lòng xác nhận mật khẩu");
                    confirmPassword.requestFocus();
                    return;
                }
                
                if (!pwd.equals(confirmPwd)) {
                    confirmPassword.setError("Mật khẩu xác nhận không khớp");
                    confirmPassword.requestFocus();
                    return;
                }
                
                if (db.isEmailOrHeExists(em, null)) {
                    email.setError("Email đã tồn tại");
                    email.requestFocus();
                    return;
                }
                
                long id = db.insertLecturer(em, nm, dp.isEmpty() ? null : dp, st, pwd);
                if (id > 0) {
                    Toast.makeText(this, "Đã thêm giảng viên thành công", Toast.LENGTH_SHORT).show();
                    loadLecturers();
                    dlg.dismiss();
                } else {
                    Toast.makeText(this, "Thêm giảng viên thất bại", Toast.LENGTH_SHORT).show();
                }
            });
        });
        
        dlg.show();
    }

    // Show edit dialog for lecturer; allow updating name, email, department and status
    private void showEditDialog(User user) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_lecturer_form, null);
        EditText name = v.findViewById(R.id.lec_name);
        EditText email = v.findViewById(R.id.lec_email);
        EditText dept = v.findViewById(R.id.lec_department);
        EditText password = v.findViewById(R.id.lec_password);
        EditText confirmPassword = v.findViewById(R.id.lec_confirm_password);
        Spinner status = v.findViewById(R.id.lec_status_spinner);

        password.setVisibility(View.GONE);
        confirmPassword.setVisibility(View.GONE);
        
        status.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"Hoạt động","Vô hiệu hóa"}));

        // prefill
        name.setText(user.name != null ? user.name : "");
        email.setText(user.email != null ? user.email : "");
        dept.setText(user.department != null ? user.department : "");
        status.setSelection(user.status == 1 ? 0 : 1);

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle("Chỉnh sửa giảng viên")
                .setView(v)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String nm = name.getText().toString().trim();
                    String em = email.getText().toString().trim();
                    String dp = dept.getText().toString().trim();
                    int st = "Hoạt động".equals(status.getSelectedItem()) ? 1 : 0;
                    if (TextUtils.isEmpty(em)) {
                        Toast.makeText(this, "Email là bắt buộc", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // check duplicate email for other users
                    android.database.Cursor c = db.getReadableDatabase().query(
                            vn.fpt.academicportal.utils.Constants.TABLE_USERS,
                            null,
                            vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL + "=? AND " + vn.fpt.academicportal.utils.Constants.COL_USER_ID + "<>?",
                            new String[]{em, String.valueOf(user.id)}, null, null, null);
                    boolean exists = c != null && c.getCount() > 0;
                    if (c != null) c.close();
                    if (exists) {
                        Toast.makeText(this, "Email đã được sử dụng bởi tài khoản khác", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    android.content.ContentValues cv = new android.content.ContentValues();
                    cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_EMAIL, em);
                    cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_NAME, nm);
                    cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_DEPARTMENT, dp.isEmpty() ? null : dp);
                    cv.put(vn.fpt.academicportal.utils.Constants.COL_USER_STATUS, st);
                    int res = db.getWritableDatabase().update(vn.fpt.academicportal.utils.Constants.TABLE_USERS, cv, vn.fpt.academicportal.utils.Constants.COL_USER_ID + "=?", new String[]{String.valueOf(user.id)});
                    if (res > 0) {
                        Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                        loadLecturers();
                    } else {
                        Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .create();
        dlg.show();
    }

    private class LecturerAdapter extends RecyclerView.Adapter<LecturerAdapter.Holder> {

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lecturer, parent, false);
            return new Holder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            User u = lecturers.get(position);
            holder.tvName.setText(u.name != null ? u.name : "");
            holder.tvDept.setText(u.department != null ? u.department : "—");
            holder.tvEmail.setText(u.email != null ? u.email : "");
            holder.btnEdit.setOnClickListener(v -> showEditDialog(u));
            holder.btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(LecturerManagementActivity.this)
                        .setTitle("Xóa giảng viên")
                        .setMessage("Bạn có chắc chắn muốn xóa giảng viên này?")
                        .setPositiveButton("Xóa", (d,w) -> {
                            int r = db.getWritableDatabase().delete(vn.fpt.academicportal.utils.Constants.TABLE_USERS, vn.fpt.academicportal.utils.Constants.COL_USER_ID + "=?", new String[]{String.valueOf(u.id)});
                            if (r>0) { Toast.makeText(LecturerManagementActivity.this, "Đã xóa", Toast.LENGTH_SHORT).show(); loadLecturers(); }
                            else Toast.makeText(LecturerManagementActivity.this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() { return lecturers.size(); }

        class Holder extends RecyclerView.ViewHolder {
            TextView tvName, tvDept, tvEmail;
            ImageButton btnEdit, btnDelete;
            Holder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tv_lecturer_name);
                tvDept = itemView.findViewById(R.id.tv_lecturer_department);
                tvEmail = itemView.findViewById(R.id.tv_lecturer_email);
                btnEdit = itemView.findViewById(R.id.btn_edit);
                btnDelete = itemView.findViewById(R.id.btn_delete);
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
