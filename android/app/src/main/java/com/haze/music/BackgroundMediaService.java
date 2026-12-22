package com.haze.music;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import androidx.core.app.NotificationCompat;

public class BackgroundMediaService extends Service {
    static final String ACTION_PLAY = "com.haze.music.action.PLAY";
    static final String ACTION_PAUSE = "com.haze.music.action.PAUSE";
    static final String EXTRA_TITLE = "title";
    static final String EXTRA_ARTIST = "artist";

    private static final String CHANNEL_ID = "haze_media_playback";
    private static final int NOTIFICATION_ID = 1002;
    private static final long PAUSE_STOP_DELAY_MS = 2 * 60 * 1000L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean playing;
    private String title = "Haze";
    private String artist = "";

    private final Runnable stopAfterPause = () -> {
        if (!playing) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE);
            } else {
                stopForeground(true);
            }
            stopSelf();
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        String action = intent.getAction();
        title = intent.getStringExtra(EXTRA_TITLE);
        if (title == null || title.isEmpty()) {
            title = "Haze";
        }
        artist = intent.getStringExtra(EXTRA_ARTIST);
        if (artist == null) {
            artist = "";
        }

        if (ACTION_PLAY.equals(action)) {
            playing = true;
            handler.removeCallbacks(stopAfterPause);
        } else if (ACTION_PAUSE.equals(action)) {
            playing = false;
            handler.removeCallbacks(stopAfterPause);
            handler.postDelayed(stopAfterPause, PAUSE_STOP_DELAY_MS);
        } else {
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        startForeground(NOTIFICATION_ID, buildNotification());
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(stopAfterPause);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private Notification buildNotification() {
        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(getPackageName());
        PendingIntent contentIntent = launchIntent == null
                ? null
                : PendingIntent.getActivity(
                        this,
                        0,
                        launchIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String content = playing
                ? (artist.isEmpty() ? title : title + " - " + artist)
                : "Paused - stops in 2 minutes";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle("Playing in Haze")
                .setContentText(content)
                .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOnlyAlertOnce(true)
                .setOngoing(true);
        if (contentIntent != null) {
            builder.setContentIntent(contentIntent);
        }
        return builder.build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Music playback", NotificationManager.IMPORTANCE_LOW);
        channel.setDescription("Shows Haze background music playback");
        NotificationManager notificationManager = getSystemService(NotificationManager.class);
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(channel);
        }
    }
}
