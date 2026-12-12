package com.example.dinepick;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.dinepick.CategoryAdapter.Category;
import com.example.dinepick.RestaurantAdapter.Restaurant;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Add / Edit Restaurant screen (admin only) — SRS Req. 6 Restaurant Management, Req. 7 Categorization.
// One screen for both modes:
//   no RESTAURANT_ID extra   → Add mode:  empty form, saving inserts a new row in "restaurants"
//   with RESTAURANT_ID extra → Edit mode: fields filled in, saving updates the row, Delete button shown
// It also listens for network changes (NetworkReceiver) so "Test link in Maps" only works online.
public class RestaurantFormActivity extends AppCompatActivity
        implements ConfirmDeleteDialogFragment.Listener, NetworkReceiver.Listener {

    // Longest allowed restaurant description
    private static final int DETAILS_MAX = 150;

    private DatabaseHelper db;
    private String adminName;

    private TextInputLayout tilName, tilCategory, tilDetails, tilMapsUrl;
    private TextInputEditText etName, etDetails, etMapsUrl;
    private MaterialAutoCompleteTextView actCategory;
    private TextView tvPreviewInitial;
    private MaterialButton btnTestLink;
    private NetworkReceiver networkReceiver;

    // Categories shown in the dropdown, and the one the admin picked (-1 = none yet)
    private final List<Category> categories = new ArrayList<>();
    private int selectedCategoryId = -1;

    // The restaurant being edited; stays null in Add mode
    private Restaurant editing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Admin screens need the admin's username from the previous screen.
        // Without it, send the user to Admin Login (SRS security requirement).
        adminName = getIntent().getStringExtra(Extras.USERNAME);
        if (adminName == null || adminName.trim().isEmpty()) {
            startActivity(new Intent(this, AdminLoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_restaurant_form);

        // Keep the form clear of the system bars and push it up above the keyboard
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        // Link the views from the layout
        TextView tvTitle = findViewById(R.id.tvTitle);
        tvPreviewInitial = findViewById(R.id.tvPreviewInitial);
        tilName = findViewById(R.id.tilName);
        tilCategory = findViewById(R.id.tilCategory);
        tilDetails = findViewById(R.id.tilDetails);
        tilMapsUrl = findViewById(R.id.tilMapsUrl);
        etName = findViewById(R.id.etName);
        actCategory = findViewById(R.id.actCategory);
        etDetails = findViewById(R.id.etDetails);
        etMapsUrl = findViewById(R.id.etMapsUrl);
        MaterialButton btnSave = findViewById(R.id.btnSave);
        MaterialButton btnDelete = findViewById(R.id.btnDelete);

        // Back arrow closes the form without saving
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Fill the category dropdown, start the live letter preview,
        // and hide each field's error as soon as the admin starts typing again
        setUpCategoryDropdown();
        setUpLivePreview();
        clearErrorWhileTyping(etName, tilName);
        clearErrorWhileTyping(etDetails, tilDetails);
        clearErrorWhileTyping(etMapsUrl, tilMapsUrl);

        // ---------------------------------------------------------- Add or Edit?
        // ManageRestaurantsActivity sends RESTAURANT_ID only when the admin taps Edit
        int restaurantId = getIntent().getIntExtra(Extras.RESTAURANT_ID, -1);
        if (restaurantId != -1) {
            editing = db.getRestaurant(restaurantId);
            if (editing == null) {
                // The restaurant was deleted meanwhile, so there is nothing to edit
                Toast.makeText(this, "Restaurant not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            // Edit mode: change the title, show Delete, and fill the fields
            tvTitle.setText("Edit restaurant");
            btnDelete.setVisibility(View.VISIBLE);
            fillForm(editing);
        } else {
            // Add mode: empty form, no Delete button
            tvTitle.setText("Add restaurant");
            btnDelete.setVisibility(View.GONE);
            // Coming from a filtered list → pre-select that category
            selectCategory(getIntent().getIntExtra(Extras.CATEGORY_ID, -1));
        }

        // Button listeners
        btnTestLink = findViewById(R.id.btnTestLink);
        btnTestLink.setOnClickListener(v -> testLink());
        // Receiver that tells this screen when the internet goes on or off
        // (registered in onResume, unregistered in onPause)
        networkReceiver = new NetworkReceiver(this);
        btnSave.setOnClickListener(v -> save());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    // ================================================================ setup
    // Fills the Category dropdown with the category names from SQLite.
    // Picking a name saves its category_id in selectedCategoryId.
    private void setUpCategoryDropdown() {
        categories.clear();
        categories.addAll(db.getAllCategories());

        List<String> names = new ArrayList<>();
        for (Category c : categories) names.add(c.name);

        actCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, names));
        actCategory.setOnItemClickListener((parent, view, position, id) -> {
            selectedCategoryId = categories.get(position).id;
            tilCategory.setError(null);
        });

        // A restaurant must belong to a category, so warn if there are none yet
        if (categories.isEmpty()) {
            tilCategory.setError("No categories yet. Add one from Manage Categories first.");
        }
    }

    // The big circle at the top shows the first letter of the name while the admin types
    private void setUpLivePreview() {
        etName.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                String name = s.toString().trim();
                tvPreviewInitial.setText(name.isEmpty()
                        ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT));
            }
        });
    }

    // Removes a field's red error message as soon as the admin edits that field
    private void clearErrorWhileTyping(TextInputEditText field, TextInputLayout layout) {
        field.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                layout.setError(null);
            }
        });
    }

    // Edit mode: put the saved values into the fields
    private void fillForm(Restaurant r) {
        etName.setText(r.name);
        etDetails.setText(r.details);
        etMapsUrl.setText(r.googleMapsUrl);
        selectCategory(r.categoryId);
    }

    // Shows the category with this id in the dropdown (does nothing for -1)
    private void selectCategory(int categoryId) {
        for (Category c : categories) {
            if (c.id == categoryId) {
                selectedCategoryId = c.id;
                actCategory.setText(c.name, false); // false = don't open the list
                return;
            }
        }
    }

    // =============================================================== actions
    // "Test link in Maps": opens the typed URL with an implicit Intent (ACTION_VIEW),
    // so the admin can check the link in Google Maps or the browser before saving
    private void testLink() {
        // Google Maps needs the internet
        if (!NetworkReceiver.isConnected(this)) {
            Toast.makeText(this, NetworkReceiver.NO_INTERNET_MESSAGE, Toast.LENGTH_SHORT).show();
            return;
        }
        String url = text(etMapsUrl);
        if (url.isEmpty()) {
            tilMapsUrl.setError("Enter a Google Maps link first");
            Toast.makeText(this, "No map link to test", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!isValidUrl(url)) {
            tilMapsUrl.setError("Link must start with http:// or https://");
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            // No app on the device can open links
            Toast.makeText(this, "No app can open this link", Toast.LENGTH_SHORT).show();
        }
    }

    // "Save Restaurant": check every field, then insert (Add) or update (Edit)
    // the row in the restaurants table, and go back to the list
    private void save() {
        String name = text(etName);
        String details = text(etDetails);
        String url = text(etMapsUrl);

        // ok becomes false if any field is wrong; all errors are shown at once
        boolean ok = true;

        if (name.isEmpty()) {
            tilName.setError("Restaurant name is required");
            ok = false;
        }
        if (selectedCategoryId == -1) {
            tilCategory.setError(categories.isEmpty()
                    ? "No categories yet. Add one from Manage Categories first."
                    : "Choose a category");
            ok = false;
        }
        if (details.length() > DETAILS_MAX) {
            tilDetails.setError("Details must be " + DETAILS_MAX + " characters or less");
            ok = false;
        }
        if (url.isEmpty()) {
            tilMapsUrl.setError("Google Maps link is required");
            ok = false;
        } else if (!isValidUrl(url)) {
            tilMapsUrl.setError("Link must start with http:// or https://");
            ok = false;
        }

        if (!ok) return;

        if (editing == null) {
            // Add mode: save which admin added it (ER: Admin MANAGES Restaurant)
            int adminId = db.getAdminId(adminName);
            long newId = adminId == -1
                    ? db.addRestaurant(name, selectedCategoryId, details, url)
                    : db.addRestaurant(name, selectedCategoryId, details, url, adminId);
            if (newId == -1) {
                Toast.makeText(this, "Could not save. Try again.", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Restaurant added", Toast.LENGTH_SHORT).show();
        } else {
            // Edit mode: update the existing row
            boolean updated = db.updateRestaurant(editing.id, name, selectedCategoryId, details, url);
            if (!updated) {
                Toast.makeText(this, "Could not save. Try again.", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Restaurant updated", Toast.LENGTH_SHORT).show();
        }
        finish(); // back to Manage Restaurants, which reloads the list in onResume
    }

    // "Delete Restaurant" (Edit mode only): ask first with the shared confirmation dialog
    private void confirmDelete() {
        ConfirmDeleteDialogFragment.newInstance(
                editing.id,
                "Delete " + editing.name + "?",
                "It will be removed from the list and from the spin wheel."
        ).show(getSupportFragmentManager(), ConfirmDeleteDialogFragment.TAG);
    }

    // Called by ConfirmDeleteDialogFragment when the admin taps "Delete"
    @Override
    public void onDeleteConfirmed(int restaurantId) {
        db.deleteRestaurant(restaurantId);
        Toast.makeText(this, "Restaurant deleted", Toast.LENGTH_SHORT).show();
        finish();
    }

    // Start listening for network changes while the screen is visible
    @Override
    protected void onResume() {
        super.onResume();
        if (networkReceiver != null) networkReceiver.register(this);
    }

    // Stop listening when the screen is hidden
    @Override
    protected void onPause() {
        super.onPause();
        if (networkReceiver != null) networkReceiver.unregister(this);
    }

    // Called by NetworkReceiver: disable "Test link in Maps" while there is no internet
    @Override
    public void onNetworkChanged(boolean connected) {
        btnTestLink.setEnabled(connected);
        // A text button keeps its color when disabled, so fade it to show it can't be used
        btnTestLink.setAlpha(connected ? 1f : 0.4f);
        if (!connected) {
            Toast.makeText(this, NetworkReceiver.NO_INTERNET_MESSAGE, Toast.LENGTH_SHORT).show();
        }
    }

    // =============================================================== helpers
    // Text of a field without spaces at the start or end ("" if empty)
    private static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    // A link is valid if it starts with http:// or https://, has a host like maps.google.com,
    // and has no spaces
    private static boolean isValidUrl(String url) {
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false;
        String host = Uri.parse(url).getHost();
        return host != null && host.contains(".") && !url.contains(" ");
    }

    // TextWatcher with empty methods, so the code above only writes afterTextChanged
    private abstract static class SimpleWatcher implements TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
    }

    @Override
    protected void onDestroy() {
        // Close the database when the screen is destroyed
        if (db != null) db.close();
        super.onDestroy();
    }
}
