package com.iphone18.promax.ui;

import android.content.Context;
import android.content.SharedPreferences;

public final class AppPrefs {
    private static final String PREFS_NAME = "iphone18_ui_state";

    public static final String KEY_UI_ENABLED = "ui_enabled";
    public static final String KEY_BOOT_ANIM = "boot_anim";
    public static final String KEY_LOCK_SCREEN = "lock_screen";
    public static final String KEY_DYNAMIC_ISLAND = "dynamic_island";
    public static final String KEY_FLOATING_ISLAND = "floating_island";
    public static final String KEY_HAPTICS = "haptics";
    public static final String KEY_DARK_GLASS = "dark_glass";
    public static final String KEY_WALLPAPER = "wallpaper_index";
    public static final String KEY_GLASS_ALPHA = "glass_ultra";
    public static final String KEY_HIDDEN_PKGS = "hidden_pkgs";

    private AppPrefs() {}

    public static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isUiEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_UI_ENABLED, false);
    }

    public static void setUiEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_UI_ENABLED, enabled).apply();
    }

    public static boolean isBootAnimEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_BOOT_ANIM, true);
    }

    public static void setBootAnimEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_BOOT_ANIM, enabled).apply();
    }

    public static boolean isLockScreenEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_LOCK_SCREEN, true);
    }

    public static void setLockScreenEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_LOCK_SCREEN, enabled).apply();
    }

    public static boolean isDynamicIslandEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_DYNAMIC_ISLAND, true);
    }

    public static void setDynamicIslandEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_DYNAMIC_ISLAND, enabled).apply();
    }

    public static boolean isFloatingIslandEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_FLOATING_ISLAND, false);
    }

    public static void setFloatingIslandEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_FLOATING_ISLAND, enabled).apply();
    }

    public static boolean isHapticsEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_HAPTICS, true);
    }

    public static void setHapticsEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_HAPTICS, enabled).apply();
    }

    public static boolean isDarkGlass(Context ctx) {
        return prefs(ctx).getBoolean(KEY_DARK_GLASS, true);
    }

    public static void setDarkGlass(Context ctx, boolean dark) {
        prefs(ctx).edit().putBoolean(KEY_DARK_GLASS, dark).apply();
    }

    public static boolean isUltraGlass(Context ctx) {
        return prefs(ctx).getBoolean(KEY_GLASS_ALPHA, true);
    }

    public static void setUltraGlass(Context ctx, boolean ultra) {
        prefs(ctx).edit().putBoolean(KEY_GLASS_ALPHA, ultra).apply();
    }

    public static int getWallpaperIndex(Context ctx) {
        return prefs(ctx).getInt(KEY_WALLPAPER, 0);
    }

    public static void setWallpaperIndex(Context ctx, int index) {
        prefs(ctx).edit().putInt(KEY_WALLPAPER, index).apply();
    }

    /**
     * Erases ONLY this app's own Apple UI theme state, caches, and preferences.
     * Never deletes, uninstalls, or modifies any user apps, files, photos, or data.
     */
    public static void eraseAppleUi(Context ctx) {
        prefs(ctx).edit().clear().putBoolean(KEY_UI_ENABLED, false).commit();
        AppRepository.clearCache();
        ThemeEngine.clearCache();
    }
}
