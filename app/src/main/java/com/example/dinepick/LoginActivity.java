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

/** User login with email + password (Req. 2). */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private TextView tvError;
    private DatabaseHelper db;

    // Manages the logged-in user's session
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        // Initialize the session manager
        sessionManager = new SessionManager(this);


        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnGoSignUp = findViewById(R.id.btnGoSignUp);
        View btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        btnGoSignUp.setOnClickListener(v -> {
            startActivity(new Intent(this, SignUpActivity.class));
            finish();
        });

        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        // clear old messages
        tilEmail.setError(null);
        tilPassword.setError(null);
        tvError.setVisibility(View.GONE);

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        // 1) empty fields -> setError on the field
        boolean ok = true;
        if (email.isEmpty()) {
            tilEmail.setError("Email is required");
            ok = false;
        }
        if (password.isEmpty()) {
            tilPassword.setError("Password is required");
            ok = false;
        }
        if (!ok) return;

        // 2) check the database
        String username = db.loginUser(email, password);

        if (username == null) {

            // Display an error message when the login credentials are incorrect
            tvError.setText("Invalid email or password");
            tvError.setVisibility(View.VISIBLE);

        } else {

            // Save the user's session after a successful login
            sessionManager.saveUserSession(username);

            // Open the home screen and pass the username
            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra(Extras.USERNAME, username);

            startActivity(intent);
            finish();
        }
    }
}