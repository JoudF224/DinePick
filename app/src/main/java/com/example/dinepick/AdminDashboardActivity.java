package com.example.dinepick;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

// Admin home screen: shows statistics, opens the management screens and logs the admin out
public class AdminDashboardActivity extends AppCompatActivity {

    // Views that show the number of categories and restaurants
    private TextView tvStatCatNum, tvStatRestNum;

    // Database helper used to read the statistics
    private DatabaseHelper db;

    // Username of the logged-in admin
    private String adminName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Get the admin username sent from the previous screen
        adminName = getIntent().getStringExtra(Extras.USERNAME);

        // Return to admin login if no admin is logged in
        if (adminName == null || adminName.trim().isEmpty()) {
            startActivity(new Intent(this, AdminLoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_dashboard);

        // Keep the content below the status bar and above the navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Open the database
        db = new DatabaseHelper(this);

        // Connect the views from the layout
        TextView tvSignedInAs = findViewById(R.id.tvSignedInAs);
        tvStatCatNum = findViewById(R.id.tvStatCatNum);
        tvStatRestNum = findViewById(R.id.tvStatRestNum);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        MaterialCardView cardManageCategories = findViewById(R.id.cardManageCategories);
        MaterialCardView cardManageRestaurants = findViewById(R.id.cardManageRestaurants);

        // Display the admin username
        tvSignedInAs.setText("Signed in as " + adminName);

        // Open the management screens
        cardManageCategories.setOnClickListener(v -> openAdminScreen(ManageCategoriesActivity.class));
        cardManageRestaurants.setOnClickListener(v -> openAdminScreen(ManageRestaurantsActivity.class));

        btnLogout.setOnClickListener(v -> {

            // Remove the saved admin session
            new SessionManager(this).logout();

            // Return to the welcome screen and clear previous screens
            Intent intent = new Intent(this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    // Open an admin screen and pass the admin username to it
    private void openAdminScreen(Class<?> screen) {
        Intent intent = new Intent(this, screen);
        intent.putExtra(Extras.USERNAME, adminName);
        startActivity(intent);
    }

    // Refresh the statistics every time the dashboard is displayed
    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) {
            tvStatCatNum.setText(String.valueOf(db.getCategoryCount()));
            tvStatRestNum.setText(String.valueOf(db.getRestaurantCount()));
        }
    }

    // Close the database when the screen is destroyed
    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}
