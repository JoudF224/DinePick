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

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvStatCatNum, tvStatRestNum;
    private DatabaseHelper db;
    private String adminName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        adminName = getIntent().getStringExtra(Extras.USERNAME);
        if (adminName == null || adminName.trim().isEmpty()) {
            startActivity(new Intent(this, AdminLoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        TextView tvSignedInAs = findViewById(R.id.tvSignedInAs);
        tvStatCatNum = findViewById(R.id.tvStatCatNum);
        tvStatRestNum = findViewById(R.id.tvStatRestNum);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        MaterialCardView cardManageCategories = findViewById(R.id.cardManageCategories);
        MaterialCardView cardManageRestaurants = findViewById(R.id.cardManageRestaurants);

        tvSignedInAs.setText("Signed in as " + adminName);

        cardManageCategories.setOnClickListener(v -> openAdminScreen(ManageCategoriesActivity.class));
        cardManageRestaurants.setOnClickListener(v -> openAdminScreen(ManageRestaurantsActivity.class));

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void openAdminScreen(Class<?> screen) {
        Intent intent = new Intent(this, screen);
        intent.putExtra(Extras.USERNAME, adminName);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) {
            tvStatCatNum.setText(String.valueOf(db.getCategoryCount()));
            tvStatRestNum.setText(String.valueOf(db.getRestaurantCount()));
        }
    }

    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}