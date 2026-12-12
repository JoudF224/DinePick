package com.example.dinepick;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dinepick.CategoryAdapter.Category;
import com.example.dinepick.RestaurantAdapter.Restaurant;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

// Manage Restaurants screen (admin only) — SRS Req. 6 Restaurant Management, Req. 7 Categorization.
// Shows every restaurant from SQLite, lets the admin filter the list by category with chips,
// opens the Add / Edit form (RestaurantFormActivity), and deletes a restaurant after the
// admin confirms in ConfirmDeleteDialogFragment.
public class ManageRestaurantsActivity extends AppCompatActivity
        implements AdminRestaurantAdapter.OnRestaurantActionListener,
        ConfirmDeleteDialogFragment.Listener {

    // Tag of the "All" chip. Real category chips use their category_id as the tag.
    private static final int ALL = -1;

    private TextView tvCount;
    private RecyclerView rvRestaurants;
    private ChipGroup chipGroupFilter;
    private DatabaseHelper db;
    private String adminName;

    // The chip that is selected now (starts on "All")
    private int selectedCategoryId = ALL;
    private String selectedCategoryName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Admin screens need the admin's username from the Dashboard.
        // Without it, send the user to Admin Login (SRS security requirement).
        adminName = getIntent().getStringExtra(Extras.USERNAME);
        if (adminName == null || adminName.trim().isEmpty()) {
            startActivity(new Intent(this, AdminLoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_manage_restaurants);

        // Keep the content clear of the status bar and navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // One shared database helper for the whole app
        db = new DatabaseHelper(this);

        // Link the views from the layout
        tvCount = findViewById(R.id.tvCount);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);
        rvRestaurants = findViewById(R.id.rvRestaurants);
        rvRestaurants.setLayoutManager(new LinearLayoutManager(this));

        // Back arrow closes this screen; the "Add Restaurant" button opens an empty form
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.fabAddRestaurant).setOnClickListener(v -> openForm(ALL));
    }

    // Runs when the admin taps a chip: remember the chosen category and reload the list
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
        // Reload every time we come back from the form, so adds, edits and deletes show at once
        if (db != null) {
            buildChips();
            loadRestaurants();
        }
    }

    // Builds the filter chips: "All" first, then one chip per category from SQLite.
    // Keeps the current selection, or goes back to "All" if that category was deleted.
    private void buildChips() {
        List<Category> categories = db.getAllCategories();

        // Does the selected category still exist?
        boolean selectionStillExists = selectedCategoryId == ALL;
        for (Category c : categories) {
            if (c.id == selectedCategoryId) {
                selectionStillExists = true;
                selectedCategoryName = c.name; // the admin may have renamed it
            }
        }
        if (!selectionStillExists) selectedCategoryId = ALL;

        // Remove the listener while rebuilding, so adding chips does not reload the list many times
        chipGroupFilter.setOnCheckedStateChangeListener(null);
        chipGroupFilter.removeAllViews();

        addChip("All", ALL);
        for (Category c : categories) addChip(c.name, c.id);

        chipGroupFilter.setOnCheckedStateChangeListener(chipListener);
    }

    // Creates one chip from item_filter_chip.xml and adds it to the ChipGroup
    private void addChip(String text, int categoryId) {
        Chip chip = (Chip) getLayoutInflater()
                .inflate(R.layout.item_filter_chip, chipGroupFilter, false);
        chip.setId(View.generateViewId()); // ChipGroup needs a unique id for each chip
        chip.setText(text);
        chip.setTag(categoryId);           // the tag tells us which category the chip is
        chipGroupFilter.addView(chip);
        if (categoryId == selectedCategoryId) chip.setChecked(true);
    }

    // Reads the restaurants from SQLite (all of them, or one category) and shows them in the list
    private void loadRestaurants() {
        List<Restaurant> restaurants = selectedCategoryId == ALL
                ? db.getAllRestaurants()
                : db.getRestaurantsByCategory(selectedCategoryId);

        rvRestaurants.setAdapter(new AdminRestaurantAdapter(restaurants, this));

        // Count line above the list, or an empty-state message when there is nothing to show
        int n = restaurants.size();
        if (n > 0) {
            tvCount.setText(n + (n == 1 ? " restaurant" : " restaurants"));
        } else if (selectedCategoryId == ALL) {
            tvCount.setText("No restaurants yet. Tap Add Restaurant to create one.");
        } else {
            tvCount.setText("No restaurants in " + selectedCategoryName + " yet.");
        }
    }

    // Opens RestaurantFormActivity with an explicit Intent.
    // restaurantId = ALL → Add mode; any other id → Edit mode for that restaurant.
    private void openForm(int restaurantId) {
        Intent intent = new Intent(this, RestaurantFormActivity.class);
        intent.putExtra(Extras.USERNAME, adminName); // the form is an admin screen too
        if (restaurantId != ALL) {
            intent.putExtra(Extras.RESTAURANT_ID, restaurantId);
        } else if (selectedCategoryId != ALL) {
            // Adding while a filter is on → pre-select that category in the form
            intent.putExtra(Extras.CATEGORY_ID, selectedCategoryId);
        }
        startActivity(intent);
    }

    // Pencil button (or tapping the row) → edit this restaurant
    @Override
    public void onEdit(Restaurant restaurant) {
        openForm(restaurant.id);
    }

    // Trash button → ask first with the shared confirmation dialog (a DialogFragment)
    @Override
    public void onDelete(Restaurant restaurant) {
        ConfirmDeleteDialogFragment.newInstance(
                restaurant.id,
                "Delete " + restaurant.name + "?",
                "It will be removed from the list and from the spin wheel."
        ).show(getSupportFragmentManager(), ConfirmDeleteDialogFragment.TAG);
    }

    // Called by ConfirmDeleteDialogFragment when the admin taps "Delete"
    @Override
    public void onDeleteConfirmed(int restaurantId) {
        db.deleteRestaurant(restaurantId);
        Toast.makeText(this, "Restaurant deleted", Toast.LENGTH_SHORT).show();
        buildChips();        // a category's restaurant count may have changed
        loadRestaurants();
    }

    @Override
    protected void onDestroy() {
        // Close the database when the screen is destroyed
        if (db != null) db.close();
        super.onDestroy();
    }
}
