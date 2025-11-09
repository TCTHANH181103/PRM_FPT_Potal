package vn.fpt.academicportal.activities;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import vn.fpt.academicportal.R;
import vn.fpt.academicportal.database.DatabaseHelper;
import vn.fpt.academicportal.utils.Constants;

public class StudentProfileActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private EditText etName, etPhone;
    private TextView tvStudentCode, tvEmail, tvRole, tvStatus;
    private Button btnUpdateProfile, btnChangePassword;
    private String userEmail;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_profile);
        
        Toolbar tb = findViewById(R.id.toolbar);
        if (tb != null) {
            tb.setTitle("Hồ sơ");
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
        
        etName = findViewById(R.id.et_name);
        etPhone = findViewById(R.id.et_phone);
        tvStudentCode = findViewById(R.id.tv_student_code);
        tvEmail = findViewById(R.id.tv_email);
        tvRole = findViewById(R.id.tv_role);
        tvStatus = findViewById(R.id.tv_status);
        btnUpdateProfile = findViewById(R.id.btn_update_profile);
        btnChangePassword = findViewById(R.id.btn_change_password);
        
        db = new DatabaseHelper(this);
        
        // Get user email from intent
        userEmail = getIntent() != null ? getIntent().getStringExtra("user_email") : null;
        
        if (userEmail != null) {
            loadUserProfile(userEmail);
        } else {
            etName.setText("Không tìm thấy thông tin");
        }
        
        btnUpdateProfile.setOnClickListener(v -> updateProfile());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
    }
    
    private void loadUserProfile(String email) {
        Cursor cursor = db.getUserByEmail(email);
        
        if (cursor != null && cursor.moveToFirst()) {
            try {
                int nameIndex = cursor.getColumnIndexOrThrow(Constants.COL_USER_NAME);
                String name = cursor.getString(nameIndex);
                etName.setText(name != null && !name.isEmpty() ? name : "");
                
                int heIndex = cursor.getColumnIndexOrThrow(Constants.COL_USER_HE);
                String heCode = cursor.isNull(heIndex) ? null : cursor.getString(heIndex);
                tvStudentCode.setText(heCode != null && !heCode.isEmpty() ? heCode : "Chưa cập nhật");
                
                int emailIndex = cursor.getColumnIndexOrThrow(Constants.COL_USER_EMAIL);
                String userEmail = cursor.getString(emailIndex);
                tvEmail.setText(userEmail != null && !userEmail.isEmpty() ? userEmail : "Chưa cập nhật");
                
                int phoneIndex = cursor.getColumnIndexOrThrow(Constants.COL_USER_PHONE);
                String phone = cursor.isNull(phoneIndex) ? null : cursor.getString(phoneIndex);
                etPhone.setText(phone != null && !phone.isEmpty() ? phone : "");
                
                int roleIndex = cursor.getColumnIndexOrThrow(Constants.COL_USER_ROLE);
                String role = cursor.getString(roleIndex);
                if ("STUDENT".equalsIgnoreCase(role)) {
                    tvRole.setText("Sinh viên");
                } else if ("ADMIN".equalsIgnoreCase(role)) {
                    tvRole.setText("Quản trị viên");
                } else {
                    tvRole.setText(role != null ? role : "Chưa xác định");
                }
                
                int statusIndex = cursor.getColumnIndexOrThrow(Constants.COL_USER_STATUS);
                String status = cursor.getString(statusIndex);
                if ("ACTIVE".equalsIgnoreCase(status)) {
                    tvStatus.setText("Đang hoạt động");
                    tvStatus.setTextColor(0xFF4CAF50);
                } else if ("INACTIVE".equalsIgnoreCase(status)) {
                    tvStatus.setText("Không hoạt động");
                    tvStatus.setTextColor(0xFFF44336);
                } else {
                    tvStatus.setText(status != null ? status : "Chưa xác định");
                    tvStatus.setTextColor(0xFF666666);
                }
                
            } catch (Exception e) {
                etName.setText("Lỗi khi tải thông tin");
                e.printStackTrace();
            } finally {
                cursor.close();
            }
        } else {
            etName.setText("Không tìm thấy thông tin người dùng");
            if (cursor != null) cursor.close();
        }
    }

    private void updateProfile() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Vui lòng nhập họ và tên");
            etName.requestFocus();
            return;
        }

        boolean success = db.updateProfile(userEmail, name, phone, null);

        if (success) {
            Toast.makeText(this, "Cập nhật hồ sơ thành công!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Cập nhật hồ sơ thất bại!", Toast.LENGTH_SHORT).show();
        }
    }

    private void showChangePasswordDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null);
        
        EditText etOldPassword = dialogView.findViewById(R.id.et_old_password);
        EditText etNewPassword = dialogView.findViewById(R.id.et_new_password);
        EditText etConfirmPassword = dialogView.findViewById(R.id.et_confirm_password);
        
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Đổi mật khẩu")
                .setView(dialogView)
                .setPositiveButton("Đổi mật khẩu", null)
                .setNegativeButton("Hủy", null)
                .create();
        
        dialog.setOnShowListener(dialogInterface -> {
            Button btnPositive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnPositive.setOnClickListener(v -> {
                String oldPassword = etOldPassword.getText().toString().trim();
                String newPassword = etNewPassword.getText().toString().trim();
                String confirmPassword = etConfirmPassword.getText().toString().trim();
                
                // Validate
                if (TextUtils.isEmpty(oldPassword)) {
                    etOldPassword.setError("Vui lòng nhập mật khẩu cũ");
                    etOldPassword.requestFocus();
                    return;
                }
                
                if (TextUtils.isEmpty(newPassword)) {
                    etNewPassword.setError("Vui lòng nhập mật khẩu mới");
                    etNewPassword.requestFocus();
                    return;
                }
                
                if (newPassword.length() < 6) {
                    etNewPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
                    etNewPassword.requestFocus();
                    return;
                }
                
                if (TextUtils.isEmpty(confirmPassword)) {
                    etConfirmPassword.setError("Vui lòng xác nhận mật khẩu");
                    etConfirmPassword.requestFocus();
                    return;
                }
                
                if (!newPassword.equals(confirmPassword)) {
                    etConfirmPassword.setError("Mật khẩu xác nhận không khớp");
                    etConfirmPassword.requestFocus();
                    return;
                }
                
                if (oldPassword.equals(newPassword)) {
                    etNewPassword.setError("Mật khẩu mới phải khác mật khẩu cũ");
                    etNewPassword.requestFocus();
                    return;
                }
                
                // Update password
                boolean success = db.updatePassword(userEmail, oldPassword, newPassword);
                
                if (success) {
                    Toast.makeText(StudentProfileActivity.this, 
                            "Đổi mật khẩu thành công!", 
                            Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(StudentProfileActivity.this, 
                            "Đổi mật khẩu thất bại! Mật khẩu cũ không đúng.", 
                            Toast.LENGTH_LONG).show();
                }
            });
        });
        
        dialog.show();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

