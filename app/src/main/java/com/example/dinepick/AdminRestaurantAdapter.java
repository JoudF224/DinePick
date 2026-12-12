package com.example.dinepick;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dinepick.RestaurantAdapter.Restaurant;

import java.util.List;
import java.util.Locale;

// RecyclerView adapter for the admin's Manage Restaurants list.
// Each row (item_admin_restaurant.xml) shows the restaurant's first letter, its name,
// its category, and Edit / Delete buttons. The buttons are passed back to the screen
// through the OnRestaurantActionListener interface.
public class AdminRestaurantAdapter extends
        RecyclerView.Adapter<AdminRestaurantAdapter.AdminRestaurantViewHolder> {

    // ManageRestaurantsActivity implements this to handle the row buttons
    public interface OnRestaurantActionListener {
        void onEdit(Restaurant restaurant);
        void onDelete(Restaurant restaurant);
    }

    private final List<Restaurant> restaurants;        // the rows to show
    private final OnRestaurantActionListener listener; // who handles Edit / Delete

    public AdminRestaurantAdapter(List<Restaurant> restaurants, OnRestaurantActionListener listener) {
        this.restaurants = restaurants;
        this.listener = listener;
    }

    // Creates one row view from item_admin_restaurant.xml
    @NonNull
    @Override
    public AdminRestaurantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_restaurant, parent, false);
        return new AdminRestaurantViewHolder(view);
    }

    // Fills one row with the restaurant at this position
    @Override
    public void onBindViewHolder(@NonNull AdminRestaurantViewHolder holder, int position) {
        Restaurant restaurant = restaurants.get(position);

        // First letter in the circle ("?" if the name is empty), then name and category badge
        String name = restaurant.name == null ? "" : restaurant.name.trim();
        holder.tvInitial.setText(name.isEmpty()
                ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT));
        holder.tvName.setText(name);
        holder.tvCategoryBadge.setText(restaurant.categoryName);

        // Pencil = edit, trash = delete, tapping the whole row = edit too
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(restaurant));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(restaurant));
        holder.itemView.setOnClickListener(v -> listener.onEdit(restaurant));
    }

    // Number of rows in the list
    @Override
    public int getItemCount() {
        return restaurants.size();
    }

    // Holds the views of one row, so findViewById runs once per row and not on every scroll
    static class AdminRestaurantViewHolder extends RecyclerView.ViewHolder {

        TextView tvInitial, tvName, tvCategoryBadge;
        View btnEdit, btnDelete;

        AdminRestaurantViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            tvName = itemView.findViewById(R.id.tvName);
            tvCategoryBadge = itemView.findViewById(R.id.tvCategoryBadge);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
