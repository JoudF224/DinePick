package com.example.dinepick;

// Shared keys used to pass data between screens with Intent extras
public final class Extras {

    // Username of the logged-in user or admin
    public static final String USERNAME = "EXTRA_USERNAME";

    // ID and name of the selected category
    public static final String CATEGORY_ID = "EXTRA_CATEGORY_ID";
    public static final String CATEGORY_NAME = "EXTRA_CATEGORY_NAME";

    // ID of the selected restaurant
    public static final String RESTAURANT_ID = "EXTRA_RESTAURANT_ID";

    // This class only holds constants, so it cannot be created
    private Extras() { }
}
