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

/** List rows for the admin's Manage Restaurants screen (item_admin_restaurant.xml). */
public class AdminRestaurantAdapter extends
        RecyclerView.Adapter<AdminRestaurantAdapter.AdminRestaurantViewHolder> {

    public interface OnRestaurantActionListener {
        void onEdit(Restaurant restaurant);
        void onDelete(Restaurant restaurant);
    }

    private final List<Restaurant> restaurants;
    private final OnRestaurantActionListener listener;

    public AdminRestaurantAdapter(List<Restaurant> restaurants, OnRestaurantActionListener listener) {
        this.restaurants = restaurants;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AdminRestaurantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_restaurant, parent, false);
        return new AdminRestaurantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminRestaurantViewHolder holder, int position) {
        Restaurant restaurant = restaurants.get(position);

        String name = restaurant.name == null ? "" : restaurant.name.trim();
        holder.tvInitial.setText(name.isEmpty()
                ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT));
        holder.tvName.setText(name);
        holder.tvCategoryBadge.setText(restaurant.categoryName);

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(restaurant));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(restaurant));
        holder.itemView.setOnClickListener(v -> listener.onEdit(restaurant));
    }

    @Override
    public int getItemCount() {
        return restaurants.size();
    }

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
