package com.example.dinepick;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Create a new user account (Req. 1) with email-format and password-strength validation. */
public class SignUpActivity extends AppCompatActivity {

    // name@domain.com : letters/digits/._%+- before @, a domain, and a dot + 2+ letters at the end
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    private static final int MIN_PASSWORD_LENGTH = 8;

    private TextInputLayout tilUsername, tilEmail, tilPassword;
    private TextInputEditText etUsername, etEmail, etPassword;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        tilUsername = findViewById(R.id.tilUsername);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnSignUp = findViewById(R.id.btnSignUp);
        Button btnGoLogin = findViewById(R.id.btnGoLogin);
        View btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        btnGoLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        // Live feedback: check the email when the user leaves the field
        etEmail.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String email = etEmail.getText().toString().trim();
                if (!email.isEmpty() && !isValidEmail(email)) {
                    tilEmail.setError("Enter a valid email, e.g. name@example.com");
                }
            }
        });

        // Clear the email error as soon as the user edits it
        etEmail.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                tilEmail.setError(null);
            }
        });

        // If a password error is showing, update it live while the user fixes the password
        etPassword.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (tilPassword.getError() != null) {
                    tilPassword.setError(passwordProblem(s.toString()));
                }
            }
        });

        btnSignUp.setOnClickListener(v -> attemptSignUp());
    }

    private void attemptSignUp() {
        tilUsername.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);

        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        boolean ok = true;

        if (username.isEmpty()) {
            tilUsername.setError("Username is required");
            ok = false;
        }

        if (email.isEmpty()) {
            tilEmail.setError("Email is required");
            ok = false;
        } else if (!isValidEmail(email)) {
            tilEmail.setError("Enter a valid email, e.g. name@example.com");
            ok = false;
        }

        String passwordError = passwordProblem(password);
        if (passwordError != null) {
            tilPassword.setError(passwordError);
            ok = false;
        }

        if (!ok) return;

        if (!db.registerUser(username, email, password)) {
            tilEmail.setError("This email is already registered");
            return;
        }

        Toast.makeText(this, "Account created. Please log in.", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Password rules: at least 8 characters, at least one uppercase letter, at least one number.
     * @return null if the password is fine, otherwise a message listing what is still missing.
     */
    private String passwordProblem(String password) {
        if (password.isEmpty()) {
            return "Password is required";
        }

        List<String> missing = new ArrayList<>();
        if (password.length() < MIN_PASSWORD_LENGTH) {
            missing.add("at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        if (!password.matches(".*[A-Z].*")) {
            missing.add("an uppercase letter");
        }
        if (!password.matches(".*[0-9].*")) {
            missing.add("a number");
        }

        if (missing.isEmpty()) return null;
        return "Password needs " + TextUtils.join(", ", missing);
    }

    /** TextWatcher with the two methods we do not need already empty. */
    private abstract static class SimpleWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) { }
    }
}