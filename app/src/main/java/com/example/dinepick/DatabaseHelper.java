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
 * The ONE shared SQLite database for Dine & Pick Wheel.
 * Everyone uses it like this:   DatabaseHelper db = new DatabaseHelper(this);
 *
 * Tables
 *   users       (id, username, email UNIQUE, password)      -> Sign Up / User Login
 *   admins      (id, username UNIQUE, password)             -> Admin Login
 *   categories  (id, name UNIQUE)                           -> Home, Manage Categories
 *   restaurants (id, name, category_id, details, google_maps_url)
 *                                                           -> lists, details, wheel, Manage Restaurants
 *
 * Passwords are stored as SHA-256 hashes, never as plain text.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "dinepick.db";
    private static final int DB_VERSION = 1;

    // Default admin account (change it here if the team wants another one)
    public static final String DEFAULT_ADMIN_USER = "admin";
    public static final String DEFAULT_ADMIN_PASS = "admin123";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ------------------------------------------------------------------ create
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL)");

        db.execSQL("CREATE TABLE admins ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL)");

        db.execSQL("CREATE TABLE categories ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL UNIQUE)");

        db.execSQL("CREATE TABLE restaurants ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "category_id INTEGER NOT NULL, "
                + "details TEXT, "
                + "google_maps_url TEXT, "
                + "FOREIGN KEY (category_id) REFERENCES categories(id))");

        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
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

    /** Default admin + sample categories. Maryam can add real restaurants from the admin screens. */
    private void seed(SQLiteDatabase db) {
        ContentValues admin = new ContentValues();
        admin.put("username", DEFAULT_ADMIN_USER);
        admin.put("password", hash(DEFAULT_ADMIN_PASS));
        db.insert("admins", null, admin);

        String[] cats = {"Burger", "Italian & Pasta", "Coffee & Desserts", "Traditional & Rice"};
        for (String c : cats) {
            ContentValues cv = new ContentValues();
            cv.put("name", c);
            db.insert("categories", null, cv);
        }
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
                "SELECT id FROM users WHERE email = ?", new String[]{email.toLowerCase()});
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

    /** @return true if the admin username+password are correct. */
    public boolean loginAdmin(String username, String password) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM admins WHERE username = ? AND password = ?",
                new String[]{username, hash(password)});
        boolean ok = c.moveToFirst();
        c.close();
        return ok;
    }

    // ================================================== CATEGORIES (Joud, Retal)
    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT c.id, c.name, COUNT(r.id) "
                        + "FROM categories c LEFT JOIN restaurants r ON r.category_id = c.id "
                        + "GROUP BY c.id, c.name ORDER BY c.id", null);
        while (c.moveToNext()) {
            list.add(new Category(c.getInt(0), c.getString(1), c.getInt(2)));
        }
        c.close();
        return list;
    }

    public int getCategoryCount() {
        return countRows("categories");
    }

    /** @return true if added, false if the name already exists. */
    public boolean addCategory(String name) {
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        return getWritableDatabase().insert("categories", null, cv) != -1;
    }

    /** @return true if renamed, false if the new name already exists. */
    public boolean updateCategory(int id, String newName) {
        ContentValues cv = new ContentValues();
        cv.put("name", newName.trim());
        return getWritableDatabase().updateWithOnConflict("categories", cv, "id = ?",
                new String[]{String.valueOf(id)}, SQLiteDatabase.CONFLICT_IGNORE) > 0;
    }

    /** Deletes the category AND its restaurants (ask the admin to confirm first). */
    public void deleteCategory(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("restaurants", "category_id = ?", new String[]{String.valueOf(id)});
        db.delete("categories", "id = ?", new String[]{String.valueOf(id)});
    }

    // ================================================ RESTAURANTS (Joud, Maryam, Lina)
    private static final String RESTAURANT_SELECT =
            "SELECT r.id, r.name, r.category_id, c.name, r.details, r.google_maps_url "
                    + "FROM restaurants r JOIN categories c ON c.id = r.category_id ";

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
                RESTAURANT_SELECT + "WHERE r.id = ?", new String[]{String.valueOf(id)});
        Restaurant r = c.moveToFirst() ? readRestaurant(c) : null;
        c.close();
        return r;
    }

    public int getRestaurantCount() {
        return countRows("restaurants");
    }

    public long addRestaurant(String name, int categoryId, String details, String googleMapsUrl) {
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        cv.put("category_id", categoryId);
        cv.put("details", details);
        cv.put("google_maps_url", googleMapsUrl);
        return getWritableDatabase().insert("restaurants", null, cv);
    }

    public boolean updateRestaurant(int id, String name, int categoryId,
                                    String details, String googleMapsUrl) {
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        cv.put("category_id", categoryId);
        cv.put("details", details);
        cv.put("google_maps_url", googleMapsUrl);
        return getWritableDatabase().update("restaurants", cv, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public void deleteRestaurant(int id) {
        getWritableDatabase().delete("restaurants", "id = ?", new String[]{String.valueOf(id)});
    }

    // ------------------------------------------------------------------ helpers
    private int countRows(String table) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + table, null);
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }
}
