package com.haze.music;

import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    private static final int NOTIFICATION_PERMISSION_REQUEST = 1001;
    private static final String PERMISSION_PREFS = "haze_permissions";
    private static final String NOTIFICATION_PERMISSION_REQUESTED = "notification_permission_requested";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        registerPlugin(BackgroundMediaPlugin.class);
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(false);
            controller.setAppearanceLightNavigationBars(false);
        }

        requestNotificationPermissionOnFirstLaunch();
    }

    private void requestNotificationPermissionOnFirstLaunch() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED) {
            return;
        }

        android.content.SharedPreferences preferences =
                getSharedPreferences(PERMISSION_PREFS, MODE_PRIVATE);
        if (!preferences.getBoolean(NOTIFICATION_PERMISSION_REQUESTED, false)) {
            preferences.edit().putBoolean(NOTIFICATION_PERMISSION_REQUESTED, true).apply();
            ActivityCompat.requestPermissions(
                    this,
                    new String[] {Manifest.permission.POST_NOTIFICATIONS},
                    NOTIFICATION_PERMISSION_REQUEST);
        }
    }
}
