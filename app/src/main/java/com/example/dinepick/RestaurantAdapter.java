package com.example.dinepick;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RestaurantAdapter extends
        RecyclerView.Adapter<RestaurantAdapter.RestaurantViewHolder> {

    private final List<Restaurant> restaurants;

    public RestaurantAdapter(List<Restaurant> restaurants) {
        this.restaurants = restaurants;
    }

    // Data model that stores restaurant information.
    public static class Restaurant {

        public final int id;
        public final String name;
        public final String details;
        public final String googleMapsUrl;
        public final int categoryId;
        public final String categoryName;

        public Restaurant(int id, String name, int categoryId,
                          String categoryName, String details,
                          String googleMapsUrl) {

            this.id = id;
            this.name = name;
            this.categoryId = categoryId;
            this.categoryName = categoryName;
            this.details = details;
            this.googleMapsUrl = googleMapsUrl;
        }

        public Restaurant(int id, String name, String details,
                          String googleMapsUrl, int categoryId) {

            this(id, name, categoryId, "", details, googleMapsUrl);
        }
    }

    @NonNull
    @Override
    public RestaurantViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_restaurant, parent, false);

        return new RestaurantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RestaurantViewHolder holder, int position) {

        // Bind restaurant data to the RecyclerView item.
        Restaurant restaurant = restaurants.get(position);

        holder.tvRestName.setText(restaurant.name);
        holder.tvRestDetails.setText(restaurant.details);

        // Display the first letter of the restaurant name or a default symbol.
        if (restaurant.name != null &&
                !restaurant.name.trim().isEmpty()) {

            holder.tvInitial.setText(
                    restaurant.name.trim().substring(0, 1)
                            .toUpperCase(java.util.Locale.ROOT)
            );

        } else {
            holder.tvInitial.setText("?");
        }

        // Open the restaurant details screen and pass the restaurant ID.
        holder.itemView.setOnClickListener(v -> {

            Intent intent = new Intent(
                    v.getContext(),
                    RestaurantDetailsActivity.class
            );

            intent.putExtra(
                    Extras.RESTAURANT_ID,
                    restaurant.id
            );

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return restaurants.size();
    }

    static class RestaurantViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvInitial;
        TextView tvRestName;
        TextView tvRestDetails;

        public RestaurantViewHolder(@NonNull View itemView) {

            super(itemView);

            tvInitial = itemView.findViewById(R.id.tvInitial);
            tvRestName = itemView.findViewById(R.id.tvRestName);
            tvRestDetails = itemView.findViewById(R.id.tvRestDetails);
        }
    }
}