package com.example.dinepick;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    TextView tvHello;
    MaterialButton btnLogout;
    RecyclerView rvCategories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        tvHello = findViewById(R.id.tvHello);
        btnLogout = findViewById(R.id.btnLogout);
        rvCategories = findViewById(R.id.rvCategories);

        String username = getIntent().getStringExtra(
                Extras.USERNAME
        );

        if (username == null || username.trim().isEmpty()) {
            username = "Guest";
        }

        tvHello.setText("Hello, " + username);

        ArrayList<CategoryAdapter.Category> categories =
                SampleData.getCategories();

        rvCategories.setLayoutManager(
                new GridLayoutManager(this, 2)
        );

        CategoryAdapter adapter =
                new CategoryAdapter(categories);

        rvCategories.setAdapter(adapter);

        btnLogout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    WelcomeActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }
}