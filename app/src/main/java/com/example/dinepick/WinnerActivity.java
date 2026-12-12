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

// Winner screen: shows the restaurant the wheel picked, with buttons to
// open it in Google Maps, view its details, or spin again.
// Listens for network changes so the Maps button is only usable online.
public class WinnerActivity extends AppCompatActivity implements NetworkReceiver.Listener {

    private Button btnOpenMaps;
    private NetworkReceiver networkReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_winner);

        // ID of the winning restaurant, sent by SpinWheelActivity
        int restaurantId = getIntent().getIntExtra(Extras.RESTAURANT_ID, -1);

        // Load the restaurant from SQLite
        DatabaseHelper db = new DatabaseHelper(this);
        Restaurant r = db.getRestaurant(restaurantId);

        // If it was deleted or the ID is invalid, close the screen
        if (r == null) {
            Toast.makeText(this, "Restaurant not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Link the views from the layout
        TextView tvWinInitial = findViewById(R.id.tvWinInitial);
        TextView tvWinName = findViewById(R.id.tvWinName);
        TextView tvWinCategory = findViewById(R.id.tvWinCategory);
        TextView tvWinDetails = findViewById(R.id.tvWinDetails);
        btnOpenMaps = findViewById(R.id.btnOpenMaps);
        Button btnViewDetails = findViewById(R.id.btnViewDetails);
        Button btnSpinAgain = findViewById(R.id.btnSpinAgain);

        // Fill the winner card: name, first letter in the circle, and details
        String name = (r.name == null) ? "" : r.name.trim();
        tvWinName.setText(name);
        tvWinInitial.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        tvWinDetails.setText(r.details);

        // Show the category tag only if the restaurant has one
        if (r.categoryName != null && !r.categoryName.isEmpty()) {
            tvWinCategory.setText(r.categoryName);
        } else {
            tvWinCategory.setVisibility(View.GONE);
        }

        // Open the restaurant's Google Maps link (implicit Intent)
        btnOpenMaps.setOnClickListener(v -> {
            String url = r.googleMapsUrl;
            if (url == null || url.trim().isEmpty()) {
                Toast.makeText(this, "No map link for this restaurant", Toast.LENGTH_SHORT).show();
                return;
            }
            // Maps needs internet, so check before opening
            if (!NetworkReceiver.isConnected(this)) {
                Toast.makeText(this, NetworkReceiver.NO_INTERNET_MESSAGE, Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (ActivityNotFoundException e) {
                // No Maps app or browser on the device
                Toast.makeText(this, "No app can open this link", Toast.LENGTH_SHORT).show();
            }
        });

        // Open the full details screen for this restaurant
        btnViewDetails.setOnClickListener(v -> {
            Intent intent = new Intent(this, RestaurantDetailsActivity.class);
            intent.putExtra(Extras.RESTAURANT_ID, r.id);
            startActivity(intent);
        });

        // Close this screen to go back to the wheel
        btnSpinAgain.setOnClickListener(v -> finish());

        networkReceiver = new NetworkReceiver(this);
    }

    // Start listening for network changes while the screen is visible
    @Override
    protected void onResume() {
        super.onResume();
        if (networkReceiver != null) networkReceiver.register(this);
    }

    // Stop listening when the screen is hidden, to avoid leaks
    @Override
    protected void onPause() {
        super.onPause();
        if (networkReceiver != null) networkReceiver.unregister(this);
    }

    // Called by NetworkReceiver when the connection changes:
    // turn the Maps button off when offline and back on when online
    @Override
    public void onNetworkChanged(boolean connected) {
        btnOpenMaps.setEnabled(connected);
        if (!connected) {
            Toast.makeText(this, NetworkReceiver.NO_INTERNET_MESSAGE, Toast.LENGTH_SHORT).show();
        }
    }
}