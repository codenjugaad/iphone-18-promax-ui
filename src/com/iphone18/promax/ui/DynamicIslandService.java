package com.iphone18.promax.ui;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;

/**
 * Optional floating Dynamic Island pill overlay that runs only when explicitly enabled
 * by the user with overlay permission. Stops immediately when user switches OFF or erases UI.
 */
public class DynamicIslandService extends Service {
    private static final String CHANNEL_ID = "island_overlay_ch";
    private WindowManager wm;
    private DynamicIslandView island;

    @Override
    public void onCreate() {
        super.onCreate();
        startForegroundSafe();
        if (!UiHelpers.canDrawOverlays(this)) {
            stopSelf();
            return;
        }
        try {
            wm = (WindowManager) getSystemService(WINDOW_SERVICE);
            island = new DynamicIslandView(this);
            island.setListener(new DynamicIslandView.Listener() {
                @Override
                public void onControlCenterRequested() {
                    Intent i = new Intent(DynamicIslandService.this, LauncherActivity.class);
                    i.putExtra("open_cc", true);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                }

                @Override
                public void onExitUiRequested() {
                    AppPrefs.setFloatingIslandEnabled(DynamicIslandService.this, false);
                    stopSelf();
                }

                @Override
                public void onTorchToggled(boolean on) {
                    island.flashMessage(on ? "Flash ON" : "Flash OFF");
                }
            });

            int type = Build.VERSION.SDK_INT >= 26
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    type,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.y = UiHelpers.dp(this, 8);
            wm.addView(island, lp);
        } catch (Exception e) {
            stopSelf();
        }
    }

    private void startForegroundSafe() {
        try {
            Intent openHub = new Intent(this, MainActivity.class);
            PendingIntent pi = PendingIntent.getActivity(this, 0, openHub,
                    PendingIntent.FLAG_IMMUTABLE);
            Notification n;
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                if (nm != null) {
                    NotificationChannel ch = new NotificationChannel(
                            CHANNEL_ID, "Dynamic Island Pill", NotificationManager.IMPORTANCE_LOW);
                    nm.createNotificationChannel(ch);
                }
                n = new Notification.Builder(this, CHANNEL_ID)
                        .setContentTitle("Dynamic Island Active")
                        .setContentText("Tap to open switch ON/OFF controls")
                        .setSmallIcon(android.R.drawable.ic_menu_compass)
                        .setContentIntent(pi)
                        .setOngoing(true)
                        .build();
            } else {
                n = new Notification.Builder(this)
                        .setContentTitle("Dynamic Island Active")
                        .setContentText("Tap to open switch ON/OFF controls")
                        .setSmallIcon(android.R.drawable.ic_menu_compass)
                        .setContentIntent(pi)
                        .setOngoing(true)
                        .build();
            }
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(18, n, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            } else {
                startForeground(18, n);
            }
        } catch (Exception ignored) {}
    }

    @Override
    public void onDestroy() {
        if (wm != null && island != null) {
            try { wm.removeView(island); } catch (Exception ignored) {}
        }
        island = null;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
