package com.example.dinepick;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import androidx.core.content.ContextCompat;

// BroadcastReceiver that listens for internet connection changes.
// Screens that open Google Maps (Winner, Restaurant Details, Restaurant Form)
// use it to block Maps and show a message when the device is offline.
public class NetworkReceiver extends BroadcastReceiver {

    // Shared message shown by every screen when there is no internet
    public static final String NO_INTERNET_MESSAGE =
            "No internet connection. Google Maps needs internet.";

    // Screens implement this to be told when the connection changes
    public interface Listener {
        void onNetworkChanged(boolean connected);
    }

    // The screen that gets notified
    private final Listener listener;

    public NetworkReceiver(Listener listener) {
        this.listener = listener;
    }

    // Called by Android when a connectivity broadcast arrives
    @Override
    public void onReceive(Context context, Intent intent) {
        if (ConnectivityManager.CONNECTIVITY_ACTION.equals(intent.getAction())) {
            // Check the current state and pass it to the screen
            listener.onNetworkChanged(isConnected(context));
        }
    }

    // Start listening for connectivity changes (called in the screen's onResume)
    public void register(Context context) {
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        // NOT_EXPORTED: other apps can't send broadcasts to this receiver
        ContextCompat.registerReceiver(context, this, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    // Stop listening (called in the screen's onPause, to avoid leaks)
    public void unregister(Context context) {
        context.unregisterReceiver(this);
    }

    // Returns true if the device currently has a network that can reach the internet.
    // Static, so screens can also call it directly before opening Maps.
    public static boolean isConnected(Context context) {
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        // The network currently in use (Wi-Fi or mobile data), or null if none
        Network network = cm.getActiveNetwork();
        if (network == null) return false;

        // Make sure that network actually provides internet access
        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}