package vn.fpt.academicportal.activities;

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

import vn.fpt.academicportal.R;

public class LecturerMainActivity extends AppCompatActivity {
    private String userEmail;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lecturer_main);
        
        Intent it = getIntent();
        userEmail = it != null ? it.getStringExtra("user_email") : null;
        userRole = it != null ? it.getStringExtra("user_role") : null;
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setTitle("Giảng viên");
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            }
        }
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvWelcome = findViewById(R.id.tv_welcome);
        TextView tvRole = findViewById(R.id.tv_role);
        View cardViewProfile = findViewById(R.id.card_view_profile);
        View cardViewClasses = findViewById(R.id.card_view_classes);

        if (userEmail != null) tvWelcome.setText("Welcome, " + userEmail);
        if (userRole != null) tvRole.setText("Role: " + userRole);

        if (cardViewProfile != null) {
            cardViewProfile.setOnClickListener(v -> {
                Intent p = new Intent(LecturerMainActivity.this, LecturerProfileActivity.class);
                if (userEmail != null) p.putExtra("user_email", userEmail);
                if (userRole != null) p.putExtra("user_role", userRole);
                startActivity(p);
            });
        }

        if (cardViewClasses != null) {
            cardViewClasses.setOnClickListener(v -> {
                Intent c = new Intent(LecturerMainActivity.this, LecturerClassesActivity.class);
                if (userEmail != null) c.putExtra("user_email", userEmail);
                if (userRole != null) c.putExtra("user_role", userRole);
                startActivity(c);
            });
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_logout) {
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
        Intent intent = new Intent(LecturerMainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
        Toast.makeText(this, "Đã đăng xuất", Toast.LENGTH_SHORT).show();
    }
}

