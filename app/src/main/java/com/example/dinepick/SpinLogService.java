package com.example.dinepick;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

/**
 * Started Service (Maryam) that writes the user's activity history to SQLite
 * on a background thread, so the UI thread never waits for the database.
 *
 *   ACTION_LOG_SPIN      → spin_wheel table              (ER: SpinWheel PICKS Restaurant)
 *   ACTION_LOG_CATEGORY  → user_category_selection table (ER: User SELECTS Category)
 *
 * Screens start it with the static helpers below (explicit Intents), e.g.
 *   SpinLogService.logSpin(this, categoryId, winner.id);
 * The service stops itself when the work is done.
 */
public class SpinLogService extends Service {

    private static final String TAG = "SpinLogService";

    public static final String ACTION_LOG_SPIN = "com.example.dinepick.action.LOG_SPIN";
    public static final String ACTION_LOG_CATEGORY = "com.example.dinepick.action.LOG_CATEGORY";

    private static final String EXTRA_CATEGORY_ID = "EXTRA_LOG_CATEGORY_ID";
    private static final String EXTRA_RESTAURANT_ID = "EXTRA_LOG_RESTAURANT_ID";
    private static final String EXTRA_USERNAME = "EXTRA_LOG_USERNAME";

    // ------------------------------------------------------------ helpers for screens
    /** Called by SpinWheelActivity when the wheel stops on a winner. */
    public static void logSpin(Context context, int categoryId, int restaurantId) {
        Intent intent = new Intent(context, SpinLogService.class);
        intent.setAction(ACTION_LOG_SPIN);
        intent.putExtra(EXTRA_CATEGORY_ID, categoryId);
        intent.putExtra(EXTRA_RESTAURANT_ID, restaurantId);
        context.startService(intent);
    }

    /** Called when a signed-in user taps a category card on Home. */
    public static void logCategorySelection(Context context, String username, int categoryId) {
        if (username == null || username.trim().isEmpty()) return;
        Intent intent = new Intent(context, SpinLogService.class);
        intent.setAction(ACTION_LOG_CATEGORY);
        intent.putExtra(EXTRA_USERNAME, username);
        intent.putExtra(EXTRA_CATEGORY_ID, categoryId);
        context.startService(intent);
    }

    // ------------------------------------------------------------------ lifecycle
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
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

    private void handle(DatabaseHelper db, Intent intent) {
        int categoryId = intent.getIntExtra(EXTRA_CATEGORY_ID, -1);

        if (ACTION_LOG_SPIN.equals(intent.getAction())) {
            int restaurantId = intent.getIntExtra(EXTRA_RESTAURANT_ID, -1);
            if (categoryId != -1 && restaurantId != -1) {
                db.saveSpinResult(categoryId, restaurantId);
                Log.d(TAG, "Spin saved: category " + categoryId + " → restaurant " + restaurantId);
            }

        } else if (ACTION_LOG_CATEGORY.equals(intent.getAction())) {
            int userId = db.getUserId(intent.getStringExtra(EXTRA_USERNAME));
            if (userId != -1 && categoryId != -1) {
                db.recordCategorySelection(userId, categoryId);
                Log.d(TAG, "Selection saved: user " + userId + " → category " + categoryId);
            }
        }
    }

    /** Started service only — no binding. */
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
