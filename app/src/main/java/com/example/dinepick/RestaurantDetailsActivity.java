package com.example.dinepick;

import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class RestaurantDetailsActivity extends AppCompatActivity {

    MaterialButton btnBack, btnOpenMaps;

    TextView tvHeroEmoji, tvName, tvCategoryBadge;
    TextView tvDetails, tvLocUrl;

    int restaurantId;

    String restaurantName = "";
    String categoryName = "";
    String details = "";
    String googleMapsUrl = "";

    DatabaseHelper db;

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
    }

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

        Intent intent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse(googleMapsUrl)
        );

        try {

            startActivity(intent);

        } catch (ActivityNotFoundException e) {

            Toast.makeText(
                    this,
                    "No application available to open Maps",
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