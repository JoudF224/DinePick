package com.example.dinepick;

import java.util.ArrayList;

public class SampleData {

    public static ArrayList<RestaurantAdapter.Restaurant> getAllRestaurants() {

        ArrayList<RestaurantAdapter.Restaurant> restaurants =
                new ArrayList<>();

        restaurants.add(new RestaurantAdapter.Restaurant(
                1,
                "Burger House",
                "Classic burgers and fries",
                "https://www.google.com/maps/search/?api=1&query=burger",
                1
        ));

        restaurants.add(new RestaurantAdapter.Restaurant(
                2,
                "Burger Station",
                "Fresh grilled burgers",
                "https://www.google.com/maps/search/?api=1&query=burger+station",
                1
        ));

        restaurants.add(new RestaurantAdapter.Restaurant(
                3,
                "Pasta House",
                "Italian pasta and pizza",
                "https://www.google.com/maps/search/?api=1&query=pasta",
                2
        ));

        restaurants.add(new RestaurantAdapter.Restaurant(
                4,
                "Little Italy",
                "Authentic Italian food",
                "https://www.google.com/maps/search/?api=1&query=italian+restaurant",
                2
        ));

        restaurants.add(new RestaurantAdapter.Restaurant(
                5,
                "Coffee Corner",
                "Coffee and desserts",
                "https://www.google.com/maps/search/?api=1&query=coffee",
                3
        ));

        restaurants.add(new RestaurantAdapter.Restaurant(
                6,
                "Rice House",
                "Traditional rice dishes",
                "https://www.google.com/maps/search/?api=1&query=rice+restaurant",
                4
        ));

        return restaurants;
    }

    public static String getCategoryName(int categoryId) {

        switch (categoryId) {

            case 1:
                return "Burger";

            case 2:
                return "Italian & Pasta";

            case 3:
                return "Coffee & Desserts";

            case 4:
                return "Traditional & Rice";

            default:
                return "Unknown";
        }
    }

    public static ArrayList<RestaurantAdapter.Restaurant>
    getRestaurantsByCategory(int categoryId) {

        ArrayList<RestaurantAdapter.Restaurant> result =
                new ArrayList<>();

        for (RestaurantAdapter.Restaurant restaurant
                : getAllRestaurants()) {

            if (restaurant.categoryId == categoryId) {
                result.add(restaurant);
            }
        }

        return result;
    }

    public static RestaurantAdapter.Restaurant
    getRestaurantById(int restaurantId) {

        for (RestaurantAdapter.Restaurant restaurant
                : getAllRestaurants()) {

            if (restaurant.id == restaurantId) {
                return restaurant;
            }
        }

        return null;
    }

    public static ArrayList<CategoryAdapter.Category> getCategories() {

        ArrayList<CategoryAdapter.Category> categories =
                new ArrayList<>();

        for (int id = 1; id <= 4; id++) {

            categories.add(new CategoryAdapter.Category(
                    id,
                    getCategoryName(id),
                    getRestaurantsByCategory(id).size()
            ));
        }

        return categories;
    }
}