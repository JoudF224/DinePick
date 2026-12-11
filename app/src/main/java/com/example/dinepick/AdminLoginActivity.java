package com.example.dinepick;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Administrator login with username + password (Req. 3). */
public class AdminLoginActivity extends AppCompatActivity {

    private TextInputLayout tilUsername, tilPassword;
    private TextInputEditText etUsername, etPassword;
    private TextView tvError;
    private DatabaseHelper db;

    // Manages the admin's login session
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        // Initialize the session manager
        sessionManager = new SessionManager(this);

        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        Button btnAdminLogin = findViewById(R.id.btnAdminLogin);
        View btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        btnAdminLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        tilUsername.setError(null);
        tilPassword.setError(null);
        tvError.setVisibility(View.GONE);

        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        boolean ok = true;
        if (username.isEmpty()) {
            tilUsername.setError("Username is required");
            ok = false;
        }
        if (password.isEmpty()) {
            tilPassword.setError("Password is required");
            ok = false;
        }
        if (!ok) return;

        // Check the admin's username and password using the database
        if (!db.loginAdmin(username, password)) {

            // Display an error message when the admin credentials are incorrect
            tvError.setText("Invalid username or password");
            tvError.setVisibility(View.VISIBLE);

        } else {

            // Save the admin's session after a successful login
            sessionManager.saveAdminSession(username);

            // Open the admin dashboard and pass the admin username
            Intent intent = new Intent(this, AdminDashboardActivity.class);
            intent.putExtra(Extras.USERNAME, username);

            startActivity(intent);
            finish();
        }
    }
}
