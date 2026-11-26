package com.example.dinepick;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class RestaurantListActivity extends AppCompatActivity {

    MaterialButton btnBack, btnSpin;

    TextView tvTitle, tvCount;

    RecyclerView rvRestaurants;

    LinearLayout layoutEmpty;

    int categoryId;
    String categoryName;

    DatabaseHelper db;

    ArrayList<RestaurantAdapter.Restaurant> restaurants;

    RestaurantAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_list);

        btnBack = findViewById(R.id.btnBack);
        btnSpin = findViewById(R.id.btnSpin);

        tvTitle = findViewById(R.id.tvTitle);
        tvCount = findViewById(R.id.tvCount);

        rvRestaurants = findViewById(R.id.rvRestaurants);
        layoutEmpty = findViewById(R.id.layoutEmpty);

        db = new DatabaseHelper(this);

        categoryId = getIntent().getIntExtra(
                Extras.CATEGORY_ID, -1
        );

        categoryName = getIntent().getStringExtra(
                Extras.CATEGORY_NAME
        );

        if (categoryName == null) {

            categoryName = "Unknown";

            for (CategoryAdapter.Category category :
                    db.getAllCategories()) {

                if (category.id == categoryId) {
                    categoryName = category.name;
                    break;
                }
            }
        }

        tvTitle.setText(
                CategoryAdapter.getEmoji(categoryName)
                        + " " + categoryName
        );

        restaurants = new ArrayList<>();

        rvRestaurants.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new RestaurantAdapter(restaurants);

        rvRestaurants.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        btnSpin.setOnClickListener(v -> {

            Intent intent = new Intent(
                    RestaurantListActivity.this,
                    SpinWheelActivity.class
            );

            intent.putExtra(
                    Extras.CATEGORY_ID,
                    categoryId
            );

            intent.putExtra(
                    Extras.CATEGORY_NAME,
                    categoryName
            );

            startActivity(intent);
        });
    }

    private void loadRestaurants() {

        restaurants.clear();

        restaurants.addAll(
                db.getRestaurantsByCategory(categoryId)
        );

        adapter.notifyDataSetChanged();

        tvCount.setText(
                restaurants.size()
                        + (restaurants.size() == 1
                        ? " restaurant in this category"
                        : " restaurants in this category")
        );

        if (restaurants.isEmpty()) {

            layoutEmpty.setVisibility(View.VISIBLE);
            rvRestaurants.setVisibility(View.GONE);
            btnSpin.setEnabled(false);

        } else {

            layoutEmpty.setVisibility(View.GONE);
            rvRestaurants.setVisibility(View.VISIBLE);
            btnSpin.setEnabled(true);
        }
    }

    @Override
    protected void onResume() {

        super.onResume();
        loadRestaurants();
    }

    @Override
    protected void onDestroy() {

        db.close();
        super.onDestroy();
    }
}