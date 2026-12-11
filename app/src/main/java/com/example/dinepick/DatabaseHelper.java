package com.example.dinepick;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

import com.example.dinepick.CategoryAdapter.Category;
import com.example.dinepick.RestaurantAdapter.Restaurant;

/**
 * The ONE shared SQLite database for Dine & Pick Wheel (matches Figure 4, the ER diagram).
 * Everyone uses it like this:   DatabaseHelper db = new DatabaseHelper(this);
 *
 * Tables (ER entity -> table)
 *   User        -> users                   (user_id, username, email, password)
 *   Admin       -> admins                  (admin_id, username, email, password)
 *   Category    -> categories              (category_id, category_name, admin_id)        Admin CREATES Category
 *   Restaurant  -> restaurants             (restaurant_id, name, details, google_maps_url,
 *                                           category_id, admin_id)                       Category CONTAINS / Admin MANAGES
 *   SpinWheel   -> spin_wheel              (wheel_id, selected_category, winning_restaurant, spun_at)
 *   User SELECTS Category -> user_category_selection (selection_id, user_id, category_id, selected_at)
 *
 * Passwords are stored as SHA-256 hashes, never as plain text.
 * NOTE: the database lives on each device/emulator separately (it is not shared over the network).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "dinepick.db";
    private static final int DB_VERSION = 4; // 2 = full ER schema, 3 = starter restaurants, 4 = exact branch links (old data is reset on upgrade)

    // Default admin account (change it here if the team wants another one)
    public static final String DEFAULT_ADMIN_USER = "admin";
    public static final String DEFAULT_ADMIN_EMAIL = "admin@dinepick.com";
    public static final String DEFAULT_ADMIN_PASS = "admin123";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ------------------------------------------------------------------ create
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users ("
                + "user_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL)");

        db.execSQL("CREATE TABLE admins ("
                + "admin_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE, "
                + "email TEXT NOT NULL, "
                + "password TEXT NOT NULL)");

        db.execSQL("CREATE TABLE categories ("
                + "category_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "category_name TEXT NOT NULL UNIQUE, "
                + "admin_id INTEGER NOT NULL, "
                + "FOREIGN KEY (admin_id) REFERENCES admins(admin_id))");

        db.execSQL("CREATE TABLE restaurants ("
                + "restaurant_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "details TEXT, "
                + "google_maps_url TEXT, "
                + "category_id INTEGER NOT NULL, "
                + "admin_id INTEGER NOT NULL, "
                + "FOREIGN KEY (category_id) REFERENCES categories(category_id), "
                + "FOREIGN KEY (admin_id) REFERENCES admins(admin_id))");

        db.execSQL("CREATE TABLE user_category_selection ("
                + "selection_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL, "
                + "category_id INTEGER NOT NULL, "
                + "selected_at TEXT DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY (user_id) REFERENCES users(user_id), "
                + "FOREIGN KEY (category_id) REFERENCES categories(category_id))");

        db.execSQL("CREATE TABLE spin_wheel ("
                + "wheel_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "selected_category INTEGER NOT NULL, "
                + "winning_restaurant INTEGER NOT NULL, "
                + "spun_at TEXT DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY (selected_category) REFERENCES categories(category_id), "
                + "FOREIGN KEY (winning_restaurant) REFERENCES restaurants(restaurant_id))");

        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS spin_wheel");
        db.execSQL("DROP TABLE IF EXISTS user_category_selection");
        db.execSQL("DROP TABLE IF EXISTS restaurants");
        db.execSQL("DROP TABLE IF EXISTS categories");
        db.execSQL("DROP TABLE IF EXISTS admins");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    /** Default admin + starter categories and restaurants (Maryam). The admin can edit or delete them later. */
    private void seed(SQLiteDatabase db) {
        ContentValues admin = new ContentValues();
        admin.put("username", DEFAULT_ADMIN_USER);
        admin.put("email", DEFAULT_ADMIN_EMAIL);
        admin.put("password", hash(DEFAULT_ADMIN_PASS));
        long adminId = db.insert("admins", null, admin);

        long burger = seedCategory(db, "Burger", adminId);
        long italian = seedCategory(db, "Italian & Pasta", adminId);
        long coffee = seedCategory(db, "Coffee & Desserts", adminId);
        long traditional = seedCategory(db, "Traditional & Rice", adminId);

        // name, details (max 150 chars), Google Maps link to one exact branch (place ID)
        seedRestaurant(db, burger, adminId, "Burgerizzr",
                "Saudi burger chain known for smash burgers and loaded fries. Al Faisaliyah branch, Dammam.",
                "https://www.google.com/maps/search/?api=1&query=26.403568,50.063467&query_place_id=ChIJU-o4l8b9ST4R2t7nAJx-0RY");
        seedRestaurant(db, burger, adminId, "Half Pound",
                "Casual burger restaurant with beef and chicken burgers and loaded fries. Al Aziziyah, Dammam.",
                "https://www.google.com/maps/search/?api=1&query=26.4587331,50.0807791&query_place_id=ChIJwT83Pon9ST4RRP-aI5feBBE");
        seedRestaurant(db, burger, adminId, "Five Guys",
                "Build-your-own burgers with many free toppings and fresh-cut fries. Al Khobar branch.",
                "https://www.google.com/maps/search/?api=1&query=26.3037785,50.2040382&query_place_id=ChIJxRYKqvDDST4RZDNaQQ977zc");

        seedRestaurant(db, italian, adminId, "Piatto",
                "Italian restaurant serving pasta, pizza and steaks. Prince Turki Street, Al Khobar.",
                "https://www.google.com/maps/search/?api=1&query=26.2985168,50.2228004&query_place_id=ChIJIzYz6UroST4RjlWLYwBtbA0");
        seedRestaurant(db, italian, adminId, "Maestro Pizza",
                "Saudi pizza chain with classic and special pizzas at friendly prices. King Saud Street, Dammam.",
                "https://www.google.com/maps/search/?api=1&query=26.4264648,50.035341&query_place_id=ChIJLe5iU5H9ST4RGA9wwNBQQsE");
        seedRestaurant(db, italian, adminId, "Sbarro",
                "New York style pizza slices and baked pasta dishes. Dareen Mall, Dammam.",
                "https://www.google.com/maps/search/?api=1&query=26.4613347,50.0649809&query_place_id=ChIJ_RU_EgD_ST4RVbTI3QtZDVM");

        seedRestaurant(db, coffee, adminId, "Barn's",
                "Local coffee shop for specialty coffee, cold drinks and pastries. Al Qadisiyah, Dammam.",
                "https://www.google.com/maps/search/?api=1&query=26.4134936,50.0737796&query_place_id=ChIJx5koQu78ST4RclO1lonGcGU");
        seedRestaurant(db, coffee, adminId, "Dr.Cafe Coffee",
                "Saudi coffee chain with hot and iced drinks and light desserts. Al Wahah, Dammam.",
                "https://www.google.com/maps/search/?api=1&query=26.3940861,50.0851322&query_place_id=ChIJGzxuRQD9ST4RAcb-JWzEZgk");
        seedRestaurant(db, coffee, adminId, "Saadeddin Pastry",
                "Arabic sweets, cakes and pastries, popular for gatherings. King Khalid Street, Dammam.",
                "https://www.google.com/maps/search/?api=1&query=26.4321155,50.0805432&query_place_id=ChIJ_____0T8ST4RXIqNNFxkj8o");

        seedRestaurant(db, traditional, adminId, "Al Romansiah",
                "Traditional Saudi rice dishes like kabsa and mandi with grilled meat. Al Faisaliyah, Dammam.",
                "https://www.google.com/maps/search/?api=1&query=26.4057892,50.0616851&query_place_id=ChIJZ40VJ-L8ST4R48LpXZGuH2c");
        seedRestaurant(db, traditional, adminId, "Al Tazaj",
                "Charcoal-grilled chicken served with rice, salads and sauces. Corniche, Al Khobar.",
                "https://www.google.com/maps/search/?api=1&query=26.3185802,50.2230197&query_place_id=ChIJlf4C7qHpST4R1Je43Bl__ec");
        seedRestaurant(db, traditional, adminId, "Shawaya House",
                "Grilled chicken with mandi rice, a simple family meal. Al Badiyah, Dammam.",
                "https://www.google.com/maps/search/?api=1&query=26.42865,50.0964091&query_place_id=ChIJTZD2R4H8ST4RwOVkye97QUg");
    }

    private long seedCategory(SQLiteDatabase db, String name, long adminId) {
        ContentValues cv = new ContentValues();
        cv.put("category_name", name);
        cv.put("admin_id", adminId);
        return db.insert("categories", null, cv);
    }

    private void seedRestaurant(SQLiteDatabase db, long categoryId, long adminId,
                                String name, String details, String mapsUrl) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("details", details);
        cv.put("google_maps_url", mapsUrl);
        cv.put("category_id", categoryId);
        cv.put("admin_id", adminId);
        db.insert("restaurants", null, cv);
    }

    // ------------------------------------------------------------ password hash
    private static String hash(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(plain.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return plain; // should never happen
        }
    }

    // =========================================================== USERS (Renad)
    /** @return true if the account was created, false if the email is already used. */
    public boolean registerUser(String username, String email, String password) {
        if (emailExists(email)) return false;
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("email", email.toLowerCase());
        cv.put("password", hash(password));
        return getWritableDatabase().insert("users", null, cv) != -1;
    }

    public boolean emailExists(String email) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT user_id FROM users WHERE email = ?", new String[]{email.toLowerCase()});
        boolean found = c.moveToFirst();
        c.close();
        return found;
    }

    /** @return the username if email+password are correct, otherwise null. */
    public String loginUser(String email, String password) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT username FROM users WHERE email = ? AND password = ?",
                new String[]{email.toLowerCase(), hash(password)});
        String username = c.moveToFirst() ? c.getString(0) : null;
        c.close();
        return username;
    }

    /** @return the user_id for this username, or -1 if not found. */
    public int getUserId(String username) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT user_id FROM users WHERE username = ? ORDER BY user_id LIMIT 1",
                new String[]{username});
        int id = c.moveToFirst() ? c.getInt(0) : -1;
        c.close();
        return id;
    }

    /** @return true if the admin username+password are correct. */
    public boolean loginAdmin(String username, String password) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT admin_id FROM admins WHERE username = ? AND password = ?",
                new String[]{username, hash(password)});
        boolean ok = c.moveToFirst();
        c.close();
        return ok;
    }

    /** @return the admin_id for this username, or -1 if not found. */
    public int getAdminId(String username) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT admin_id FROM admins WHERE username = ?", new String[]{username});
        int id = c.moveToFirst() ? c.getInt(0) : -1;
        c.close();
        return id;
    }

    /** First admin in the table (used when a screen does not pass an admin id). */
    private int getDefaultAdminId() {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT admin_id FROM admins ORDER BY admin_id LIMIT 1", null);
        int id = c.moveToFirst() ? c.getInt(0) : 1;
        c.close();
        return id;
    }

    // ================================================== CATEGORIES (Joud, Retal)
    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT c.category_id, c.category_name, COUNT(r.restaurant_id) "
                        + "FROM categories c LEFT JOIN restaurants r ON r.category_id = c.category_id "
                        + "GROUP BY c.category_id, c.category_name ORDER BY c.category_id", null);
        while (c.moveToNext()) {
            list.add(new Category(c.getInt(0), c.getString(1), c.getInt(2)));
        }
        c.close();
        return list;
    }

    public int getCategoryCount() {
        return countRows("categories");
    }

    /** @return true if added, false if the name already exists. (Admin CREATES Category) */
    public boolean addCategory(String name) {
        return addCategory(name, getDefaultAdminId());
    }

    public boolean addCategory(String name, int adminId) {
        ContentValues cv = new ContentValues();
        cv.put("category_name", name.trim());
        cv.put("admin_id", adminId);
        return getWritableDatabase().insert("categories", null, cv) != -1;
    }

    /** @return true if renamed, false if the new name already exists. */
    public boolean updateCategory(int id, String newName) {
        ContentValues cv = new ContentValues();
        cv.put("category_name", newName.trim());
        return getWritableDatabase().updateWithOnConflict("categories", cv, "category_id = ?",
                new String[]{String.valueOf(id)}, SQLiteDatabase.CONFLICT_IGNORE) > 0;
    }

    /** Deletes the category AND its restaurants (ask the admin to confirm first). */
    public void deleteCategory(int id) {
        SQLiteDatabase db = getWritableDatabase();
        String cat = String.valueOf(id);
        db.delete("spin_wheel", "selected_category = ? OR winning_restaurant IN "
                + "(SELECT restaurant_id FROM restaurants WHERE category_id = ?)", new String[]{cat, cat});
        db.delete("user_category_selection", "category_id = ?", new String[]{cat});
        db.delete("restaurants", "category_id = ?", new String[]{cat});
        db.delete("categories", "category_id = ?", new String[]{cat});
    }

    // ===================================== USER SELECTS CATEGORY (Joud's Home screen)
    /** Call when the user taps a category card on Home. */
    public void recordCategorySelection(int userId, int categoryId) {
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("category_id", categoryId);
        getWritableDatabase().insert("user_category_selection", null, cv);
    }

    // ================================================ RESTAURANTS (Joud, Maryam, Lina)
    private static final String RESTAURANT_SELECT =
            "SELECT r.restaurant_id, r.name, r.category_id, c.category_name, r.details, r.google_maps_url "
                    + "FROM restaurants r JOIN categories c ON c.category_id = r.category_id ";

    private Restaurant readRestaurant(Cursor c) {
        return new Restaurant(c.getInt(0), c.getString(1), c.getInt(2),
                c.getString(3), c.getString(4), c.getString(5));
    }

    public List<Restaurant> getAllRestaurants() {
        List<Restaurant> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(RESTAURANT_SELECT + "ORDER BY r.name", null);
        while (c.moveToNext()) list.add(readRestaurant(c));
        c.close();
        return list;
    }

    public List<Restaurant> getRestaurantsByCategory(int categoryId) {
        List<Restaurant> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                RESTAURANT_SELECT + "WHERE r.category_id = ? ORDER BY r.name",
                new String[]{String.valueOf(categoryId)});
        while (c.moveToNext()) list.add(readRestaurant(c));
        c.close();
        return list;
    }

    /** @return the restaurant, or null if the id does not exist. */
    public Restaurant getRestaurant(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                RESTAURANT_SELECT + "WHERE r.restaurant_id = ?", new String[]{String.valueOf(id)});
        Restaurant r = c.moveToFirst() ? readRestaurant(c) : null;
        c.close();
        return r;
    }

    public int getRestaurantCount() {
        return countRows("restaurants");
    }

    /** Admin MANAGES Restaurant. Returns the new restaurant_id, or -1 on failure. */
    public long addRestaurant(String name, int categoryId, String details, String googleMapsUrl) {
        return addRestaurant(name, categoryId, details, googleMapsUrl, getDefaultAdminId());
    }

    public long addRestaurant(String name, int categoryId, String details,
                              String googleMapsUrl, int adminId) {
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        cv.put("category_id", categoryId);
        cv.put("details", details);
        cv.put("google_maps_url", googleMapsUrl);
        cv.put("admin_id", adminId);
        return getWritableDatabase().insert("restaurants", null, cv);
    }

    public boolean updateRestaurant(int id, String name, int categoryId,
                                    String details, String googleMapsUrl) {
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        cv.put("category_id", categoryId);
        cv.put("details", details);
        cv.put("google_maps_url", googleMapsUrl);
        return getWritableDatabase().update("restaurants", cv, "restaurant_id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public void deleteRestaurant(int id) {
        SQLiteDatabase db = getWritableDatabase();
        String rid = String.valueOf(id);
        db.delete("spin_wheel", "winning_restaurant = ?", new String[]{rid});
        db.delete("restaurants", "restaurant_id = ?", new String[]{rid});
    }

    // ============================================================ SPIN WHEEL (Lina)
    /** Call when the wheel stops. Returns the new wheel_id, or -1 on failure. (SpinWheel PICKS Restaurant) */
    public long saveSpinResult(int selectedCategoryId, int winningRestaurantId) {
        ContentValues cv = new ContentValues();
        cv.put("selected_category", selectedCategoryId);
        cv.put("winning_restaurant", winningRestaurantId);
        return getWritableDatabase().insert("spin_wheel", null, cv);
    }

    // ------------------------------------------------------------------ helpers
    private int countRows(String table) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + table, null);
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }
}