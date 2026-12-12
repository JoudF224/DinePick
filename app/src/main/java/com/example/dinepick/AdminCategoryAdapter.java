package com.example.dinepick;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dinepick.CategoryAdapter.Category;

import java.util.List;

// Adapter that displays the categories list in the Manage Categories screen
public class AdminCategoryAdapter extends
        RecyclerView.Adapter<AdminCategoryAdapter.AdminCategoryViewHolder> {

    // Sends the Edit and Delete clicks to ManageCategoriesActivity
    public interface OnCategoryActionListener {
        void onEdit(Category category);
        void onDelete(Category category);
    }

    // Categories to display and the screen that handles the clicks
    private final List<Category> categories;
    private final OnCategoryActionListener listener;

    // Background colors used for the emoji circle
    private final int[] tints = {
            R.color.primary_light,
            R.color.accent_light,
            R.color.tint_sage,
            R.color.tint_plum
    };

    public AdminCategoryAdapter(List<Category> categories, OnCategoryActionListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    // Create one row from item_admin_category.xml
    @NonNull
    @Override
    public AdminCategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_category, parent, false);
        return new AdminCategoryViewHolder(view);
    }

    // Fill one row with the category data
    @Override
    public void onBindViewHolder(@NonNull AdminCategoryViewHolder holder, int position) {
        Category category = categories.get(position);

        // Display the emoji and the category name
        holder.tvEmoji.setText(CategoryAdapter.getEmoji(category.name));
        holder.tvName.setText(category.name);

        // Display the number of restaurants and the category ID
        String places = category.count + (category.count == 1 ? " restaurant" : " restaurants");
        holder.tvMeta.setText(places + " · ID " + category.id);

        // Give each row a different emoji background color
        int tint = ContextCompat.getColor(holder.itemView.getContext(),
                tints[position % tints.length]);
        holder.tvEmoji.setBackgroundTintList(ColorStateList.valueOf(tint));

        // Edit, Delete and row clicks are handled by the activity
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(category));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(category));
        holder.itemView.setOnClickListener(v -> listener.onEdit(category));
    }

    // Number of rows in the list
    @Override
    public int getItemCount() {
        return categories.size();
    }

    // Holds the views of one row
    static class AdminCategoryViewHolder extends RecyclerView.ViewHolder {

        TextView tvEmoji, tvName, tvMeta;
        View btnEdit, btnDelete;

        AdminCategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvEmoji);
            tvName = itemView.findViewById(R.id.tvName);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
