package vn.fpt.academicportal;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(vn.fpt.academicportal.R.layout.activity_main);
        
        Intent it = getIntent();
        String email = it != null ? it.getStringExtra("user_email") : null;
        String role = it != null ? it.getStringExtra("user_role") : null;
        
        // Wire up toolbar as action bar so we can show Up (back) button
        Toolbar toolbar = findViewById(vn.fpt.academicportal.R.id.toolbar);
        if (toolbar != null) {
            // Set title based on role
            if ("STUDENT".equalsIgnoreCase(role)) {
                toolbar.setTitle("Sinh viên");
            } else if ("ADMIN".equalsIgnoreCase(role)) {
                toolbar.setTitle("Admin");
            } else {
                toolbar.setTitle("Trang chủ");
            }
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                // Don't show back button on MainActivity (home page)
                getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            }
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(vn.fpt.academicportal.R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvWelcome = findViewById(vn.fpt.academicportal.R.id.tv_welcome);
        TextView tvRole = findViewById(vn.fpt.academicportal.R.id.tv_role);
        TextView tvAdminSection = findViewById(vn.fpt.academicportal.R.id.tv_admin_section);
        TextView tvStudentSection = findViewById(vn.fpt.academicportal.R.id.tv_student_section);
        
        View cardManageStudents = findViewById(vn.fpt.academicportal.R.id.card_manage_students);
        View cardManageLecturers = findViewById(vn.fpt.academicportal.R.id.card_manage_lecturers);
        View cardManageSubjects = findViewById(vn.fpt.academicportal.R.id.card_manage_subjects);
        View cardManageClasses = findViewById(vn.fpt.academicportal.R.id.card_manage_classes);
        View managementButtons = findViewById(vn.fpt.academicportal.R.id.management_buttons);

        View studentActions = findViewById(vn.fpt.academicportal.R.id.student_actions);
        View cardViewTimetable = findViewById(vn.fpt.academicportal.R.id.card_view_timetable);
        View cardViewAttendance = findViewById(vn.fpt.academicportal.R.id.card_view_attendance);
        View cardViewProfile = findViewById(vn.fpt.academicportal.R.id.card_view_profile);

        if (email != null) tvWelcome.setText("Welcome, " + email);
        if (role != null) tvRole.setText("Role: " + role);

        if ("ADMIN".equalsIgnoreCase(role)) {
            if (tvAdminSection != null) tvAdminSection.setVisibility(View.VISIBLE);
            if (managementButtons != null) managementButtons.setVisibility(View.VISIBLE);
            
            if (cardManageStudents != null) {
                cardManageStudents.setOnClickListener(v -> {
                    Intent m = new Intent(MainActivity.this, vn.fpt.academicportal.activities.StudentManagementActivity.class);
                    startActivity(m);
                });
            }

            if (cardManageLecturers != null) {
                cardManageLecturers.setOnClickListener(v -> {
                    Intent l = new Intent(MainActivity.this, vn.fpt.academicportal.activities.LecturerManagementActivity.class);
                    startActivity(l);
                });
            }

            if (cardManageSubjects != null) {
                cardManageSubjects.setOnClickListener(v -> {
                    Intent s = new Intent(MainActivity.this, vn.fpt.academicportal.activities.SubjectManagementActivity.class);
                    startActivity(s);
                });
            }

            if (cardManageClasses != null) {
                cardManageClasses.setOnClickListener(v -> {
                    Intent c = new Intent(MainActivity.this, vn.fpt.academicportal.activities.ClassManagementActivity.class);
                    startActivity(c);
                });
            }

            if (studentActions != null) studentActions.setVisibility(View.GONE);
            if (tvStudentSection != null) tvStudentSection.setVisibility(View.GONE);
        } else if ("STUDENT".equalsIgnoreCase(role)) {
            if (managementButtons != null) managementButtons.setVisibility(View.GONE);
            if (tvAdminSection != null) tvAdminSection.setVisibility(View.GONE);

            if (studentActions != null) studentActions.setVisibility(View.VISIBLE);
            if (tvStudentSection != null) tvStudentSection.setVisibility(View.VISIBLE);

            if (cardViewTimetable != null) {
                cardViewTimetable.setOnClickListener(v -> {
                    Intent t = new Intent(MainActivity.this, vn.fpt.academicportal.activities.StudentTimetableActivity.class);
                    if (email != null) t.putExtra("user_email", email);
                    if (role != null) t.putExtra("user_role", role);
                    startActivity(t);
                });
            }

            if (cardViewAttendance != null) {
                cardViewAttendance.setOnClickListener(v -> {
                    Intent a = new Intent(MainActivity.this, vn.fpt.academicportal.activities.StudentAttendanceActivity.class);
                    if (email != null) a.putExtra("user_email", email);
                    if (role != null) a.putExtra("user_role", role);
                    startActivity(a);
                });
            }

            if (cardViewProfile != null) {
                cardViewProfile.setOnClickListener(v -> {
                    Intent p = new Intent(MainActivity.this, vn.fpt.academicportal.activities.StudentProfileActivity.class);
                    if (email != null) p.putExtra("user_email", email);
                    if (role != null) p.putExtra("user_role", role);
                    startActivity(p);
                });
            }
        } else {
            if (managementButtons != null) managementButtons.setVisibility(View.GONE);
            if (tvAdminSection != null) tvAdminSection.setVisibility(View.GONE);
            if (studentActions != null) studentActions.setVisibility(View.GONE);
            if (tvStudentSection != null) tvStudentSection.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(vn.fpt.academicportal.R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == vn.fpt.academicportal.R.id.menu_logout) {
            showLogoutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    logout();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void logout() {
        // Navigate to LoginActivity and clear back stack
        Intent intent = new Intent(MainActivity.this, vn.fpt.academicportal.activities.LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
        Toast.makeText(this, "Đã đăng xuất", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        // handle toolbar Up button - disable for MainActivity
        return false;
    }

}
