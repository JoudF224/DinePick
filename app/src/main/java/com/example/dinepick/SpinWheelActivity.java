package com.example.dinepick;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.example.dinepick.RestaurantAdapter.Restaurant;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Spin Wheel screen: shows the restaurants of the chosen category on a wheel
// and randomly picks one when the user taps SPIN
public class SpinWheelActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spin_wheel);

        // Category the user picked on the Home screen
        int categoryId = getIntent().getIntExtra(Extras.CATEGORY_ID, -1);
        String categoryName = getIntent().getStringExtra(Extras.CATEGORY_NAME);

        // Link the views from the layout
        SpinWheelView wheel = findViewById(R.id.wheelView);
        Button btnSpin = findViewById(R.id.btnSpin);
        TextView tvStatus = findViewById(R.id.tvStatus);
        TextView tvCategoryBadge = findViewById(R.id.tvCategoryBadge);
        ChipGroup chipGroupLegend = findViewById(R.id.chipGroupLegend);

        // Back button returns to the previous screen
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Show the category name in the badge at the top
        if (categoryName != null) {
            tvCategoryBadge.setText(categoryName);
        }

        // Load this category's restaurants from SQLite
        DatabaseHelper db = new DatabaseHelper(this);

        List<Restaurant> restaurants = db.getRestaurantsByCategory(categoryId);

        // Put the restaurant names on the wheel (one slice each)
        List<String> names = new ArrayList<>();
        for (Restaurant r : restaurants) {
            names.add(r.name);
        }
        wheel.setItems(names);

        // Build the "On the wheel" legend: one chip per restaurant,
        // with a dot in the same color as its slice
        float density = getResources().getDisplayMetrics().density;
        for (int i = 0; i < names.size(); i++) {
            Chip chip = new Chip(this);
            chip.setText(names.get(i));
            chip.setTextSize(12);
            chip.setTypeface(ResourcesCompat.getFont(this, R.font.poppins_medium));
            chip.setChipIconResource(R.drawable.dot);
            chip.setChipIconTint(ColorStateList.valueOf(wheel.getSliceColor(i)));
            chip.setChipIconSize(10 * density);
            chip.setChipBackgroundColorResource(R.color.surface);
            chip.setChipStrokeColorResource(R.color.outline);
            chip.setChipStrokeWidth(1 * density);
            chip.setEnsureMinTouchTargetSize(false);
            chip.setClickable(false); // legend only, not tappable
            chipGroupLegend.addView(chip);
        }

        // No restaurants: disable SPIN and tell the user
        if (names.isEmpty()) {
            btnSpin.setEnabled(false);
            tvStatus.setText("No restaurants in this category yet");
            return;
        }
        tvStatus.setText(names.size() + " options on the wheel");

        btnSpin.setOnClickListener(v -> {
            // Pick the winner randomly first, then animate the wheel to land on it
            int winnerIndex = new Random().nextInt(restaurants.size());
            Restaurant winner = restaurants.get(winnerIndex);

            // Disable SPIN while the wheel is turning
            btnSpin.setEnabled(false);
            tvStatus.setText("Spinning…");

            // Runs when the spin animation finishes
            wheel.spinTo(winnerIndex, () -> {
                // Save this spin to SQLite in the background (spin_wheel table)
                SpinLogService.logSpin(this, categoryId, winner.id);

                // Open the Winner screen and pass the winning restaurant's ID
                Intent intent = new Intent(this, WinnerActivity.class);
                intent.putExtra(Extras.RESTAURANT_ID, winner.id);
                startActivity(intent);

                // Reset so the user can spin again when they come back
                btnSpin.setEnabled(true);
                tvStatus.setText(names.size() + " options on the wheel");
            });
        });
    }
}