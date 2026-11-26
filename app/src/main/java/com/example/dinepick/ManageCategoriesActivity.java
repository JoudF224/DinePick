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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class ManageCategoriesActivity extends AppCompatActivity
        implements AdminCategoryAdapter.OnCategoryActionListener {

    private TextView tvCount;
    private RecyclerView rvCategories;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String adminName = getIntent().getStringExtra(Extras.USERNAME);
        if (adminName == null || adminName.trim().isEmpty()) {
            startActivity(new Intent(this, AdminLoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_manage_categories);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        tvCount = findViewById(R.id.tvCount);
        rvCategories = findViewById(R.id.rvCategories);
        rvCategories.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.fabAddCategory).setOnClickListener(v -> showCategoryDialog(null));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) loadCategories();
    }

    private void loadCategories() {
        List<Category> categories = db.getAllCategories();
        rvCategories.setAdapter(new AdminCategoryAdapter(categories, this));

        int n = categories.size();
        if (n == 0) {
            tvCount.setText("No categories yet. Tap Add Category to create one.");
        } else {
            tvCount.setText(n + (n == 1 ? " category" : " categories"));
        }
    }

    @Override
    public void onEdit(Category category) {
        showCategoryDialog(category);
    }

    @Override
    public void onDelete(Category category) {
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Delete " + category.name + "?")
                .setMessage("This also removes its restaurants.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, which) -> {
                    db.deleteCategory(category.id);
                    Toast.makeText(this, "Category deleted", Toast.LENGTH_SHORT).show();
                    loadCategories();
                })
                .show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(this, R.color.error));
    }

    private void showCategoryDialog(Category category) {
        boolean isEdit = category != null;

        View view = getLayoutInflater().inflate(R.layout.dialog_category, null);
        TextView tvDialogTitle = view.findViewById(R.id.tvDialogTitle);
        TextInputLayout tilCategoryName = view.findViewById(R.id.tilCategoryName);
        TextInputEditText etCategoryName = view.findViewById(R.id.etCategoryName);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancel);
        MaterialButton btnSave = view.findViewById(R.id.btnSave);

        tvDialogTitle.setText(isEdit ? "Edit category" : "New category");
        if (isEdit) {
            etCategoryName.setText(category.name);
            etCategoryName.setSelection(category.name.length());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(view)
                .setBackground(ContextCompat.getDrawable(this, R.drawable.bg_dialog))
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            tilCategoryName.setError(null);
            String name = etCategoryName.getText() == null
                    ? "" : etCategoryName.getText().toString().trim();

            if (name.isEmpty()) {
                tilCategoryName.setError("Category name is required");
                return;
            }

            if (isEdit && name.equals(category.name)) {
                dialog.dismiss();
                return;
            }

            boolean ok = isEdit
                    ? db.updateCategory(category.id, name)
                    : db.addCategory(name);

            if (!ok) {
                tilCategoryName.setError("This category already exists");
                return;
            }

            Toast.makeText(this, isEdit ? "Category updated" : "Category added",
                    Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            loadCategories();
        });

        dialog.show();
    }

    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}