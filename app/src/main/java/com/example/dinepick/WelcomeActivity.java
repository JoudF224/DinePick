package com.example.dinepick;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Launcher screen: routes to User Login, Sign Up or Admin Login. */
public class WelcomeActivity extends AppCompatActivity {

    // Manages saved user and admin sessions
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize the session manager
        sessionManager = new SessionManager(this);

        // Check whether an account is already logged in
        if (sessionManager.isLoggedIn()) {

            // Retrieve the saved username and account role
            String username = sessionManager.getUsername();
            String role = sessionManager.getRole();

            Intent intent;

            // Navigate admins directly to the admin dashboard
            if (SessionManager.ROLE_ADMIN.equals(role)) {

                intent = new Intent(this, AdminDashboardActivity.class);

            } else {

                // Navigate regular users directly to the home screen
                intent = new Intent(this, HomeActivity.class);
            }

            // Pass the saved username to the destination activity
            intent.putExtra(Extras.USERNAME, username);

            // Clear previous screens so Back does not return to Welcome
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }

        // Show the Welcome screen only when no saved session exists
        setContentView(R.layout.activity_welcome);

        ViewCompat.setOnApplyWindowInsetsListener(

                findViewById(R.id.main), (v,insets)->

                {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return insets;
                });

        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnCreateAccount = findViewById(R.id.btnCreateAccount);
        Button btnAdminLink = findViewById(R.id.btnAdminLink);

        btnLogin.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));

        btnCreateAccount.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));

        btnAdminLink.setOnClickListener(v ->
                startActivity(new Intent(this, AdminLoginActivity.class)));
    }
    }


