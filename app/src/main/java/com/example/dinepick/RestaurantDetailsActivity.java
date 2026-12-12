
package com.example.dinepick;

import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class RestaurantDetailsActivity extends AppCompatActivity
        implements NetworkReceiver.Listener {

    MaterialButton btnBack, btnOpenMaps;

    TextView tvHeroEmoji, tvName, tvCategoryBadge;
    TextView tvDetails, tvLocUrl;

    int restaurantId;

    String restaurantName = "";
    String categoryName = "";
    String details = "";
    String googleMapsUrl = "";

    DatabaseHelper db;
    NetworkReceiver networkReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_details);

        btnBack = findViewById(R.id.btnBack);
        btnOpenMaps = findViewById(R.id.btnOpenMaps);

        tvHeroEmoji = findViewById(R.id.tvHeroEmoji);
        tvName = findViewById(R.id.tvName);
        tvCategoryBadge = findViewById(R.id.tvCategoryBadge);
        tvDetails = findViewById(R.id.tvDetails);
        tvLocUrl = findViewById(R.id.tvLocUrl);

        db = new DatabaseHelper(this);

        restaurantId = getIntent().getIntExtra(
                Extras.RESTAURANT_ID, -1
        );

        loadRestaurant();

        if (restaurantName.isEmpty()) {

            Toast.makeText(
                    this,
                    "Restaurant not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        String emoji = CategoryAdapter.getEmoji(categoryName);

        tvHeroEmoji.setText(emoji);
        tvName.setText(restaurantName);
        tvCategoryBadge.setText(emoji + " " + categoryName);
        tvDetails.setText(details);

        if (googleMapsUrl == null ||
                googleMapsUrl.trim().isEmpty()) {

            tvLocUrl.setText("Location unavailable");
            btnOpenMaps.setEnabled(false);

        } else {

            tvLocUrl.setText(googleMapsUrl);
            btnOpenMaps.setEnabled(true);
        }

        btnBack.setOnClickListener(v -> finish());

        btnOpenMaps.setOnClickListener(v -> openGoogleMaps());

        networkReceiver = new NetworkReceiver(this);
    }

    // Retrieve restaurant details from the SQLite database.
    private void loadRestaurant() {

        RestaurantAdapter.Restaurant restaurant =
                db.getRestaurant(restaurantId);

        if (restaurant != null) {

            restaurantName = restaurant.name;
            categoryName = restaurant.categoryName;
            details = restaurant.details;
            googleMapsUrl = restaurant.googleMapsUrl;
        }
    }

    private void openGoogleMaps() {

        if (googleMapsUrl == null ||
                googleMapsUrl.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Location unavailable",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Check internet connectivity before opening Google Maps.
        if (!NetworkReceiver.isConnected(this)) {

            Toast.makeText(
                    this,
                    NetworkReceiver.NO_INTERNET_MESSAGE,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Use an implicit intent to open the restaurant location.
        Intent intent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse(googleMapsUrl)
        );

        try {

            startActivity(intent);

            // Handle the case when no application can open the location.
        } catch (ActivityNotFoundException e) {

            Toast.makeText(
                    this,
                    "No application available to open Maps",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (networkReceiver != null) {

            // Register the receiver to monitor network connectivity changes.
            networkReceiver.register(this);
            onNetworkChanged(NetworkReceiver.isConnected(this));
        }
    }

    @Override
    protected void onPause() {

        super.onPause();

        if (networkReceiver != null) {

            // Unregister the receiver when the activity is paused.
            networkReceiver.unregister(this);
        }
    }

    @Override
    // Update the Maps button based on network connectivity and link availability.
    public void onNetworkChanged(boolean connected) {

        boolean hasLink = googleMapsUrl != null
                && !googleMapsUrl.trim().isEmpty();

        btnOpenMaps.setEnabled(connected && hasLink);

        if (!connected) {

            Toast.makeText(
                    this,
                    NetworkReceiver.NO_INTERNET_MESSAGE,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onDestroy() {

        db.close();
        super.onDestroy();
    }
}
