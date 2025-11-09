package vn.fpt.academicportal.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import vn.fpt.academicportal.R;
import vn.fpt.academicportal.database.DatabaseHelper;

public class CreateUserActivity extends AppCompatActivity {
    private EditText emailInput, nameInput, passwordInput, heInput, phoneInput;
    private Spinner roleSpinner, statusSpinner;
    // btnCreate is used only in onCreate; keep it local
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_user);

        emailInput = findViewById(R.id.create_email);
        nameInput = findViewById(R.id.create_name);
        passwordInput = findViewById(R.id.create_password);
        heInput = findViewById(R.id.create_he);
        phoneInput = findViewById(R.id.create_phone);
        roleSpinner = findViewById(R.id.create_role_spinner);
        statusSpinner = findViewById(R.id.create_status_spinner);
        Button btnCreate = findViewById(R.id.create_btn);

        db = new DatabaseHelper(this);

        ArrayAdapter<CharSequence> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"STUDENT", "LECTURER"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);

        ArrayAdapter<CharSequence> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"Active", "Disabled"});
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(statusAdapter);

        // Use lambda for the click listener
        btnCreate.setOnClickListener(v -> createUser());
    }

    private void createUser() {
        String email = emailInput.getText().toString().trim();
        String name = nameInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String role = (String) roleSpinner.getSelectedItem();
        String he = heInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        int status = "Active".equals(statusSpinner.getSelectedItem()) ? 1 : 0;

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(name) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill email, name and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check duplicates: email or HE
        if (db.isEmailOrHeExists(email, he)) {
            Toast.makeText(this, "Email or HE code already exists", Toast.LENGTH_LONG).show();
            return;
        }

        long id = db.insertUserWithPassword(email, name, role, password, he.isEmpty() ? null : he, phone.isEmpty() ? null : phone, status);
        if (id > 0) {
            Toast.makeText(this, "User created", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to create user (maybe email or HE exists)", Toast.LENGTH_LONG).show();
        }
    }
}
