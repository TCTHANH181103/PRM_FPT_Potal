package vn.fpt.academicportal.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import vn.fpt.academicportal.R;
import vn.fpt.academicportal.database.DatabaseHelper;
import vn.fpt.academicportal.models.User;
import vn.fpt.academicportal.MainActivity;

public class LoginActivity extends AppCompatActivity {
    private EditText emailInput;
    private EditText passwordInput;
    private Button btnLogin;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        btnLogin = findViewById(R.id.btn_login);

        db = new DatabaseHelper(this);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });
    }

    private void attemptLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = db.authenticateUser(email, password);
        if (user == null) {
            Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
            return;
        }

        if (user.status != 1) {
            Toast.makeText(this, "Account is disabled", Toast.LENGTH_SHORT).show();
            return;
        }

        // Login success — navigate based on role
        Intent it;
        if ("LECTURER".equalsIgnoreCase(user.role)) {
            it = new Intent(LoginActivity.this, vn.fpt.academicportal.activities.LecturerMainActivity.class);
        } else {
            it = new Intent(LoginActivity.this, MainActivity.class);
        }
        it.putExtra("user_email", user.email);
        it.putExtra("user_role", user.role);
        startActivity(it);
        finish();
    }
}
