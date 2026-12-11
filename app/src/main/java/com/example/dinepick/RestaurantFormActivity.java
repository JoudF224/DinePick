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

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.dinepick.CategoryAdapter.Category;
import com.example.dinepick.RestaurantAdapter.Restaurant;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * B4 · Add / Edit Restaurant (Maryam) — Req. 6, 7.
 * Same screen for both modes:
 *   no EXTRA_RESTAURANT_ID  → Add mode  (insert)
 *   with EXTRA_RESTAURANT_ID → Edit mode (fields pre-filled, update, Delete button visible)
 */
public class RestaurantFormActivity extends AppCompatActivity {

    private static final int DETAILS_MAX = 150;

    private DatabaseHelper db;
    private String adminName;

    private TextInputLayout tilName, tilCategory, tilDetails, tilMapsUrl;
    private TextInputEditText etName, etDetails, etMapsUrl;
    private MaterialAutoCompleteTextView actCategory;
    private TextView tvPreviewInitial;

    private final List<Category> categories = new ArrayList<>();
    private int selectedCategoryId = -1;

    /** null in Add mode. */
    private Restaurant editing;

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

        setContentView(R.layout.activity_restaurant_form);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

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

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        setUpCategoryDropdown();
        setUpLivePreview();
        clearErrorWhileTyping(etName, tilName);
        clearErrorWhileTyping(etDetails, tilDetails);
        clearErrorWhileTyping(etMapsUrl, tilMapsUrl);

        // ---------------------------------------------------------- Add or Edit?
        int restaurantId = getIntent().getIntExtra(Extras.RESTAURANT_ID, -1);
        if (restaurantId != -1) {
            editing = db.getRestaurant(restaurantId);
            if (editing == null) {
                Toast.makeText(this, "Restaurant not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            tvTitle.setText("Edit restaurant");
            btnDelete.setVisibility(View.VISIBLE);
            fillForm(editing);
        } else {
            tvTitle.setText("Add restaurant");
            btnDelete.setVisibility(View.GONE);
            // Coming from a filtered list → pre-select that category
            selectCategory(getIntent().getIntExtra(Extras.CATEGORY_ID, -1));
        }

        findViewById(R.id.btnTestLink).setOnClickListener(v -> testLink());
        btnSave.setOnClickListener(v -> save());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    // ================================================================ setup
    /** Exposed dropdown filled with category names from SQLite. */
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

        if (categories.isEmpty()) {
            tilCategory.setError("No categories yet. Add one from Manage Categories first.");
        }
    }

    /** Big circle shows the first letter of the name while the admin types. */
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

    private void clearErrorWhileTyping(TextInputEditText field, TextInputLayout layout) {
        field.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                layout.setError(null);
            }
        });
    }

    private void fillForm(Restaurant r) {
        etName.setText(r.name);
        etDetails.setText(r.details);
        etMapsUrl.setText(r.googleMapsUrl);
        selectCategory(r.categoryId);
    }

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
    /** Opens the typed URL with ACTION_VIEW so the admin can check it. */
    private void testLink() {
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
            Toast.makeText(this, "No app can open this link", Toast.LENGTH_SHORT).show();
        }
    }

    /** Validate → insert (Add) or update (Edit) the restaurants table → finish(). */
    private void save() {
        String name = text(etName);
        String details = text(etDetails);
        String url = text(etMapsUrl);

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
            boolean updated = db.updateRestaurant(editing.id, name, selectedCategoryId, details, url);
            if (!updated) {
                Toast.makeText(this, "Could not save. Try again.", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Restaurant updated", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private void confirmDelete() {
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Delete " + editing.name + "?")
                .setMessage("It will be removed from the list and from the spin wheel.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, which) -> {
                    db.deleteRestaurant(editing.id);
                    Toast.makeText(this, "Restaurant deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(this, R.color.error));
    }

    // =============================================================== helpers
    private static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    private static boolean isValidUrl(String url) {
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false;
        String host = Uri.parse(url).getHost();
        return host != null && host.contains(".") && !url.contains(" ");
    }

    /** TextWatcher with empty defaults, so we only override afterTextChanged. */
    private abstract static class SimpleWatcher implements TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
    }

    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}
