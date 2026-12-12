package com.example.dinepick;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class CategoryAdapter extends
        RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private final List<Category> categories;

    private final int[] colors = {
            R.color.primary_light,
            R.color.accent_light,
            R.color.tint_sage,
            R.color.tint_plum
    };

    private final String username;

    public CategoryAdapter(List<Category> categories) {
        this(categories, null);
    }

    public CategoryAdapter(List<Category> categories, String username) {
        this.categories = categories;
        this.username = username;
    }

    // Data model for each restaurant category.
    public static class Category {

        public final int id;
        public final String name;
        public final int count;

        public Category(int id, String name, int count) {
            this.id = id;
            this.name = name;
            this.count = count;
        }
    }

    // Return a matching emoji based on the category name.
    public static String getEmoji(String name) {

        String value = name.toLowerCase(Locale.ROOT);

        if (value.contains("burger"))
            return "🍔";

        if (value.contains("italian") || value.contains("pasta"))
            return "🍝";

        if (value.contains("coffee") || value.contains("dessert"))
            return "☕";

        if (value.contains("traditional") || value.contains("rice"))
            return "🍚";

        if (value.contains("pizza"))
            return "🍕";

        if (value.contains("chicken"))
            return "🍗";

        if (value.contains("sushi"))
            return "🍣";

        return "🍽️";
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);

        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CategoryViewHolder holder, int position) {

        // Bind category data to the RecyclerView item
        Category category = categories.get(position);

        holder.tvCatName.setText(category.name);
        holder.tvCatEmoji.setText(getEmoji(category.name));
        holder.tvCatCount.setText(
                category.count + (category.count == 1 ? " place" : " places")
        );

        // Cycle through the available background colors.
        int color = ContextCompat.getColor(
                holder.itemView.getContext(),
                colors[position % colors.length]
        );

        holder.tvCatEmoji.setBackgroundTintList(
                ColorStateList.valueOf(color)
        );

        holder.itemView.setOnClickListener(v -> {

            // Open the restaurant list for the selected category.
            Intent intent = new Intent(
                    v.getContext(),
                    RestaurantListActivity.class
            );

            intent.putExtra(Extras.CATEGORY_ID, category.id);
            intent.putExtra(Extras.CATEGORY_NAME, category.name);

            // User SELECTS Category , saved to SQLite in the background
            SpinLogService.logCategorySelection(v.getContext(), username, category.id);

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class CategoryViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvCatEmoji, tvCatName, tvCatCount;

        public CategoryViewHolder(@NonNull View itemView) {

            super(itemView);

            tvCatEmoji = itemView.findViewById(R.id.tvCatEmoji);
            tvCatName = itemView.findViewById(R.id.tvCatName);
            tvCatCount = itemView.findViewById(R.id.tvCatCount);
        }
    }
}