package com.example.dinepick;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dinepick.CategoryAdapter.Category;

import java.util.List;

// Admin screen to view, add, edit and delete categories
public class ManageCategoriesActivity extends AppCompatActivity
        implements AdminCategoryAdapter.OnCategoryActionListener,
        CategoryDialogFragment.Listener,
        ConfirmDeleteDialogFragment.Listener {

    // Number of categories text and the categories list
    private TextView tvCount;
    private RecyclerView rvCategories;

    // Database helper used to read and delete categories
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Return to admin login if no admin is logged in
        String adminName = getIntent().getStringExtra(Extras.USERNAME);
        if (adminName == null || adminName.trim().isEmpty()) {
            startActivity(new Intent(this, AdminLoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_manage_categories);

        // Keep the content below the status bar and above the navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Open the database
        db = new DatabaseHelper(this);

        // Connect the views and show the categories as a vertical list
        tvCount = findViewById(R.id.tvCount);
        rvCategories = findViewById(R.id.rvCategories);
        rvCategories.setLayoutManager(new LinearLayoutManager(this));

        // Back button returns to the dashboard
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Add button opens the category dialog fragment in Add mode
        findViewById(R.id.fabAddCategory).setOnClickListener(v ->
                CategoryDialogFragment.newInstance()
                        .show(getSupportFragmentManager(), CategoryDialogFragment.TAG));
    }

    // Reload the categories every time the screen is displayed
    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) loadCategories();
    }

    // Read all categories from the database and display them
    private void loadCategories() {
        List<Category> categories = db.getAllCategories();
        rvCategories.setAdapter(new AdminCategoryAdapter(categories, this));

        // Display the number of categories or an empty message
        int n = categories.size();
        if (n == 0) {
            tvCount.setText("No categories yet. Tap Add Category to create one.");
        } else {
            tvCount.setText(n + (n == 1 ? " category" : " categories"));
        }
    }

    // Edit button opens the category dialog fragment in Edit mode
    @Override
    public void onEdit(Category category) {
        CategoryDialogFragment.newInstance(category.id, category.name)
                .show(getSupportFragmentManager(), CategoryDialogFragment.TAG);
    }

    // Delete button asks for confirmation before deleting
    @Override
    public void onDelete(Category category) {
        ConfirmDeleteDialogFragment.newInstance(
                category.id,
                "Delete " + category.name + "?",
                "This also removes its restaurants."
        ).show(getSupportFragmentManager(), ConfirmDeleteDialogFragment.TAG);
    }

    // Called by CategoryDialogFragment after a category is added or updated
    @Override
    public void onCategorySaved() {
        loadCategories();
    }

    // Called by ConfirmDeleteDialogFragment when the admin confirms the delete
    @Override
    public void onDeleteConfirmed(int categoryId) {
        db.deleteCategory(categoryId);
        Toast.makeText(this, "Category deleted", Toast.LENGTH_SHORT).show();
        loadCategories();
    }

    // Close the database when the screen is destroyed
    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}
