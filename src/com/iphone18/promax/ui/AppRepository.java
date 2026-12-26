package com.iphone18.promax.ui;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class AppRepository {
    public interface Callback {
        void onAppsLoaded(List<AppInfo> apps);
    }

    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static List<AppInfo> cachedApps = null;

    private AppRepository() {}

    public static void clearCache() {
        cachedApps = null;
    }

    public static void loadAppsAsync(final Context ctx, final Callback callback) {
        if (cachedApps != null && !cachedApps.isEmpty()) {
            callback.onAppsLoaded(new ArrayList<>(cachedApps));
            return;
        }
        final Context appCtx = ctx.getApplicationContext();
        EXEC.execute(new Runnable() {
            @Override
            public void run() {
                final List<AppInfo> list = loadAppsSync(appCtx);
                cachedApps = list;
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onAppsLoaded(new ArrayList<>(list));
                    }
                });
            }
        });
    }

    private static List<AppInfo> loadAppsSync(Context ctx) {
        int iconSize = Math.max(120, Math.min(180, UiHelpers.dp(ctx, 60)));
        List<AppInfo> result = new ArrayList<>();

        // Add sleek flagship built-in iOS experiences first (never replaces real apps!)
        result.add(new AppInfo("Settings", ctx.getPackageName(), "ios.settings",
                "Utilities", AppInfo.TYPE_BUILTIN_SETTINGS, ThemeEngine.createIosSettingsIcon(iconSize)));
        result.add(new AppInfo("Calculator", ctx.getPackageName(), "ios.calculator",
                "Utilities", AppInfo.TYPE_BUILTIN_CALCULATOR, ThemeEngine.createIosCalculatorIcon(iconSize)));
        result.add(new AppInfo("Clock", ctx.getPackageName(), "ios.clock",
                "Utilities", AppInfo.TYPE_BUILTIN_CLOCK, ThemeEngine.createIosClockIcon(iconSize)));
        result.add(new AppInfo("Exit UI", ctx.getPackageName(), "ios.switchoff",
                "Utilities", AppInfo.TYPE_SWITCH_OFF, ThemeEngine.createSwitchOffIcon(iconSize)));

        PackageManager pm = ctx.getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> resolved;
        try {
            resolved = pm.queryIntentActivities(mainIntent, 0);
        } catch (Throwable t) {
            resolved = new ArrayList<>();
        }
        List<AppInfo> realApps = new ArrayList<>();
        String selfPkg = ctx.getPackageName();

        for (ResolveInfo ri : resolved) {
            try {
                if (ri.activityInfo == null) continue;
                String pkg = ri.activityInfo.packageName;
                if (selfPkg.equals(pkg)) continue;
                String act = ri.activityInfo.name;
                CharSequence cs = ri.loadLabel(pm);
                String label = cs != null ? cs.toString() : pkg;
                Bitmap bmp;
                try {
                    Drawable raw = ri.loadIcon(pm);
                    bmp = UiHelpers.drawableToSquircle(raw, iconSize);
                } catch (Throwable e) {
                    bmp = ThemeEngine.createIosSettingsIcon(iconSize);
                }
                realApps.add(new AppInfo(label, pkg, act, categorize(pkg, label), AppInfo.TYPE_REAL_APP, bmp));
            } catch (Throwable ignored) {}
        }

        Collections.sort(realApps, new Comparator<AppInfo>() {
            @Override
            public int compare(AppInfo a, AppInfo b) {
                return a.label.compareToIgnoreCase(b.label);
            }
        });

        result.addAll(realApps);
        return result;
    }

    private static String categorize(String pkg, String label) {
        String s = (pkg + " " + label).toLowerCase(Locale.ROOT);
        if (containsAny(s, "whatsapp", "instagram", "facebook", "telegram", "snapchat", "twitter", "x.", "discord", "reddit", "messenger", "signal", "threads", "linkedin", "chat", "sms", "mms", "dialer", "phone", "contacts")) {
            return "Social";
        }
        if (containsAny(s, "youtube", "netflix", "spotify", "music", "video", "gallery", "photos", "camera", "tiktok", "primevideo", "hotstar", "jiosaavn", "vlc", "podcast", "mxplayer")) {
            return "Entertainment";
        }
        if (containsAny(s, "chrome", "browser", "firefox", "opera", "brave", "edge", "mail", "gmail", "outlook", "docs", "sheets", "slides", "drive", "notion", "notes", "keep", "calendar", "office", "pdf", "zoom", "meet", "teams")) {
            return "Productivity";
        }
        if (containsAny(s, "game", "pubg", "bgmi", "cod", "clash", "roblox", "minecraft", "chess", "candy", "freefire", "genshin", "subway", "ludo", "brawl")) {
            return "Games";
        }
        if (containsAny(s, "pay", "bank", "upi", "gpay", "phonepe", "paytm", "wallet", "bhim", "finance", "stock", "zerodha", "groww", "amazon", "flipkart", "myntra", "swiggy", "zomato", "uber", "ola", "shop", "store")) {
            return "Finance & Shop";
        }
        if (containsAny(s, "map", "navigation", "weather", "clock", "calc", "settings", "files", "filemanager", "recorder", "compass", "tool", "clean", "translate", "scanner")) {
            return "Utilities";
        }
        return "Other Apps";
    }

    private static boolean containsAny(String src, String... words) {
        for (String w : words) {
            if (src.contains(w)) return true;
        }
        return false;
    }
}
