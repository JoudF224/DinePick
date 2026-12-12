package com.example.dinepick;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

// Started Service that saves the user's history in SQLite on a background thread,
// so the screen (UI thread) never waits for the database.
//   ACTION_LOG_SPIN      → spin_wheel table              (ER: SpinWheel PICKS Restaurant)
//   ACTION_LOG_CATEGORY  → user_category_selection table (ER: User SELECTS Category)
// Screens start it with the static helpers below, which build explicit Intents, e.g.
//   SpinLogService.logSpin(this, categoryId, winner.id);
// The service stops itself when the work is done. It is declared in AndroidManifest.xml.
public class SpinLogService extends Service {

    // Name shown in Logcat messages
    private static final String TAG = "SpinLogService";

    // The two jobs this service can do (the Intent's action says which one)

    public static final String ACTION_LOG_SPIN = "com.example.dinepick.action.LOG_SPIN";
    public static final String ACTION_LOG_CATEGORY = "com.example.dinepick.action.LOG_CATEGORY";

    // Keys for the data sent inside the Intent
    private static final String EXTRA_CATEGORY_ID = "EXTRA_LOG_CATEGORY_ID";
    private static final String EXTRA_RESTAURANT_ID = "EXTRA_LOG_RESTAURANT_ID";
    private static final String EXTRA_USERNAME = "EXTRA_LOG_USERNAME";

    // ------------------------------------------------------------ helpers for screens
    // Called by SpinWheelActivity when the wheel stops on a winner.
    // Builds an explicit Intent with the action and the two ids, then starts the service.
    public static void logSpin(Context context, int categoryId, int restaurantId) {
        Intent intent = new Intent(context, SpinLogService.class);
        intent.setAction(ACTION_LOG_SPIN);
        intent.putExtra(EXTRA_CATEGORY_ID, categoryId);
        intent.putExtra(EXTRA_RESTAURANT_ID, restaurantId);
        context.startService(intent);
    }

    // Called (through CategoryAdapter) when a signed-in user taps a category card on Home.
    public static void logCategorySelection(Context context, String username, int categoryId) {
        // Guests have no account, so there is nothing to save for them
        if (username == null || username.trim().isEmpty()) return;
        Intent intent = new Intent(context, SpinLogService.class);
        intent.setAction(ACTION_LOG_CATEGORY);
        intent.putExtra(EXTRA_USERNAME, username);
        intent.putExtra(EXTRA_CATEGORY_ID, categoryId);
        context.startService(intent);
    }

    // ------------------------------------------------------------------ lifecycle
    // Runs each time a screen calls startService(); startId identifies this request
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Android may restart a service with a null Intent; then there is no work to do
        if (intent == null) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        // Database work runs on a worker thread, not on the main (UI) thread
        new Thread(() -> {
            DatabaseHelper db = new DatabaseHelper(getApplicationContext());
            try {
                handle(db, intent);
            } catch (Exception e) {
                Log.e(TAG, "Could not save history", e);
            } finally {
                db.close();
                stopSelf(startId); // stop once this request is finished
            }
        }).start();

        return START_NOT_STICKY; // history is not critical: don't restart if killed
    }

    // Reads the action and the extras, then calls the matching DatabaseHelper method
    private void handle(DatabaseHelper db, Intent intent) {
        int categoryId = intent.getIntExtra(EXTRA_CATEGORY_ID, -1);

        if (ACTION_LOG_SPIN.equals(intent.getAction())) {
            int restaurantId = intent.getIntExtra(EXTRA_RESTAURANT_ID, -1);
            if (categoryId != -1 && restaurantId != -1) {
                db.saveSpinResult(categoryId, restaurantId);
                Log.d(TAG, "Spin saved: category " + categoryId + " → restaurant " + restaurantId);
            }

        } else if (ACTION_LOG_CATEGORY.equals(intent.getAction())) {
            // The Intent carries the username; the table needs the user's id
            int userId = db.getUserId(intent.getStringExtra(EXTRA_USERNAME));
            if (userId != -1 && categoryId != -1) {
                db.recordCategorySelection(userId, categoryId);
                Log.d(TAG, "Selection saved: user " + userId + " → category " + categoryId);
            }
        }
    }

    // This is a started service, not a bound one, so binding is not supported
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
