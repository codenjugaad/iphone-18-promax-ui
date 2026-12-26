package com.iphone18.promax.ui;

import android.graphics.Bitmap;

public final class AppInfo {
    public static final int TYPE_REAL_APP = 0;
    public static final int TYPE_BUILTIN_CALCULATOR = 1;
    public static final int TYPE_BUILTIN_CLOCK = 2;
    public static final int TYPE_BUILTIN_SETTINGS = 3;
    public static final int TYPE_SWITCH_OFF = 4;

    public final String label;
    public final String packageName;
    public final String activityName;
    public final String category;
    public final int type;
    public Bitmap squircleIcon;

    public AppInfo(String label, String packageName, String activityName, String category, int type, Bitmap icon) {
        this.label = label;
        this.packageName = packageName;
        this.activityName = activityName;
        this.category = category;
        this.type = type;
        this.squircleIcon = icon;
    }

    public String key() {
        return type + ":" + packageName + "/" + activityName;
    }
}
