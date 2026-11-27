package com.example.dinepick;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dinepick.RestaurantAdapter.Restaurant;

public class WinnerActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_winner);

        int restaurantId = getIntent().getIntExtra(Extras.RESTAURANT_ID, -1);

        DatabaseHelper db = new DatabaseHelper(this);
        Restaurant r = db.getRestaurant(restaurantId);

        if (r == null) {
            Toast.makeText(this, "Restaurant not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvWinInitial = findViewById(R.id.tvWinInitial);
        TextView tvWinName = findViewById(R.id.tvWinName);
        TextView tvWinCategory = findViewById(R.id.tvWinCategory);
        TextView tvWinDetails = findViewById(R.id.tvWinDetails);
        Button btnOpenMaps = findViewById(R.id.btnOpenMaps);
        Button btnViewDetails = findViewById(R.id.btnViewDetails);
        Button btnSpinAgain = findViewById(R.id.btnSpinAgain);

        String name = (r.name == null) ? "" : r.name.trim();
        tvWinName.setText(name);
        tvWinInitial.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        tvWinDetails.setText(r.details);

        if (r.categoryName != null && !r.categoryName.isEmpty()) {
            tvWinCategory.setText(r.categoryName);
        } else {
            tvWinCategory.setVisibility(View.GONE);
        }

        btnOpenMaps.setOnClickListener(v -> {
            String url = r.googleMapsUrl;
            if (url == null || url.trim().isEmpty()) {
                Toast.makeText(this, "No map link for this restaurant", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "No app can open this link", Toast.LENGTH_SHORT).show();
            }
        });

        btnViewDetails.setOnClickListener(v -> {
            Intent intent = new Intent(this, RestaurantDetailsActivity.class);
            intent.putExtra(Extras.RESTAURANT_ID, r.id);
            startActivity(intent);
        });

        btnSpinAgain.setOnClickListener(v -> finish());
    }
}