package com.example.dinepick;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    TextView tvHello;
    MaterialButton btnLogout;
    RecyclerView rvCategories;

    DatabaseHelper db;

    // Username used to record category selections.
    String signedInUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        tvHello = findViewById(R.id.tvHello);
        btnLogout = findViewById(R.id.btnLogout);
        rvCategories = findViewById(R.id.rvCategories);

        db = new DatabaseHelper(this);

        String username = getIntent().getStringExtra(
                Extras.USERNAME
        );

        signedInUser = username;

        if (username == null || username.trim().isEmpty()) {
            username = "Guest";
        }

        tvHello.setText("Hello, " + username);

        // Display categories in a two-column grid.
        rvCategories.setLayoutManager(
                new GridLayoutManager(this, 2)
        );

        btnLogout.setOnClickListener(v -> {

            // Clear the saved session from SharedPreferences.
            new SessionManager(this).logout();

            Intent intent = new Intent(
                    HomeActivity.this,
                    WelcomeActivity.class
            );

            // Prevent returning to the home screen after logout.
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }

    // Load categories from SQLite and display them using the adapter
    private void loadCategories() {

        List<CategoryAdapter.Category> categories =
                db.getAllCategories();

        CategoryAdapter adapter =
                new CategoryAdapter(categories, signedInUser);

        rvCategories.setAdapter(adapter);
    }

    @Override
    protected void onResume() {

        super.onResume();

        // Refresh categories to reflect any database changes.
        loadCategories();
    }

    @Override
    protected void onDestroy() {

        db.close();
        super.onDestroy();
    }
}