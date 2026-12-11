package com.example.dinepick;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dinepick.CategoryAdapter.Category;
import com.example.dinepick.RestaurantAdapter.Restaurant;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/**
 * B4 · Manage Restaurants (Maryam) — Req. 6 Restaurant Management, Req. 7 Categorization.
 * The admin sees every restaurant, filters by category with chips,
 * opens Add / Edit (RestaurantFormActivity) and deletes after a confirmation.
 */
public class ManageRestaurantsActivity extends AppCompatActivity
        implements AdminRestaurantAdapter.OnRestaurantActionListener {

    /** Chip tag for "All" — real categories use their category_id. */
    private static final int ALL = -1;

    private TextView tvCount;
    private RecyclerView rvRestaurants;
    private ChipGroup chipGroupFilter;
    private DatabaseHelper db;
    private String adminName;

    private int selectedCategoryId = ALL;
    private String selectedCategoryName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Admin screens are unreachable without admin login (SRS security requirement)
        adminName = getIntent().getStringExtra(Extras.USERNAME);
        if (adminName == null || adminName.trim().isEmpty()) {
            startActivity(new Intent(this, AdminLoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_manage_restaurants);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        tvCount = findViewById(R.id.tvCount);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);
        rvRestaurants = findViewById(R.id.rvRestaurants);
        rvRestaurants.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.fabAddRestaurant).setOnClickListener(v -> openForm(ALL));

    }

    /** Tapping a chip filters the list by that category. */
    private final ChipGroup.OnCheckedStateChangeListener chipListener = (group, checkedIds) -> {
        if (checkedIds.isEmpty()) return;
        Chip chip = group.findViewById(checkedIds.get(0));
        selectedCategoryId = (int) chip.getTag();
        selectedCategoryName = chip.getText().toString();
        loadRestaurants();
    };

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time we come back from the form, so adds/edits/deletes show at once
        if (db != null) {
            buildChips();
            loadRestaurants();
        }
    }

    /** One chip per category from SQLite; first chip is "All". Keeps the current selection. */
    private void buildChips() {
        List<Category> categories = db.getAllCategories();

        boolean selectionStillExists = selectedCategoryId == ALL;
        for (Category c : categories) {
            if (c.id == selectedCategoryId) {
                selectionStillExists = true;
                selectedCategoryName = c.name;
            }
        }
        if (!selectionStillExists) selectedCategoryId = ALL;

        chipGroupFilter.setOnCheckedStateChangeListener(null);
        chipGroupFilter.removeAllViews();

        addChip("All", ALL);
        for (Category c : categories) addChip(c.name, c.id);

        chipGroupFilter.setOnCheckedStateChangeListener(chipListener);
    }

    private void addChip(String text, int categoryId) {
        Chip chip = (Chip) getLayoutInflater()
                .inflate(R.layout.item_filter_chip, chipGroupFilter, false);
        chip.setId(View.generateViewId());
        chip.setText(text);
        chip.setTag(categoryId);
        chipGroupFilter.addView(chip);
        if (categoryId == selectedCategoryId) chip.setChecked(true);
    }

    private void loadRestaurants() {
        List<Restaurant> restaurants = selectedCategoryId == ALL
                ? db.getAllRestaurants()
                : db.getRestaurantsByCategory(selectedCategoryId);

        rvRestaurants.setAdapter(new AdminRestaurantAdapter(restaurants, this));

        int n = restaurants.size();
        if (n > 0) {
            tvCount.setText(n + (n == 1 ? " restaurant" : " restaurants"));
        } else if (selectedCategoryId == ALL) {
            tvCount.setText("No restaurants yet. Tap Add Restaurant to create one.");
        } else {
            tvCount.setText("No restaurants in " + selectedCategoryName + " yet.");
        }
    }

    /** restaurantId = ALL → add mode, otherwise edit mode. */
    private void openForm(int restaurantId) {
        Intent intent = new Intent(this, RestaurantFormActivity.class);
        intent.putExtra(Extras.USERNAME, adminName);
        if (restaurantId != ALL) {
            intent.putExtra(Extras.RESTAURANT_ID, restaurantId);
        } else if (selectedCategoryId != ALL) {
            // Adding while a filter is on → pre-select that category in the form
            intent.putExtra(Extras.CATEGORY_ID, selectedCategoryId);
        }
        startActivity(intent);
    }

    @Override
    public void onEdit(Restaurant restaurant) {
        openForm(restaurant.id);
    }

    @Override
    public void onDelete(Restaurant restaurant) {
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Delete " + restaurant.name + "?")
                .setMessage("It will be removed from the list and from the spin wheel.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, which) -> {
                    db.deleteRestaurant(restaurant.id);
                    Toast.makeText(this, "Restaurant deleted", Toast.LENGTH_SHORT).show();
                    buildChips();
                    loadRestaurants();
                })
                .show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(this, R.color.error));
    }

    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}
