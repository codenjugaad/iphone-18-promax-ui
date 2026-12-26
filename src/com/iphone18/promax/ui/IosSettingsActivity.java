package com.iphone18.promax.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/** iPhone 18 Pro Max Settings view with real theme controls + safe Switch OFF / Erase Apple UI buttons. */
public class IosSettingsActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiHelpers.dp(this, 18), UiHelpers.dp(this, 48),
                UiHelpers.dp(this, 18), UiHelpers.dp(this, 36));

        TextView back = new TextView(this);
        back.setText("‹  Home");
        back.setTextColor(0xFF0A84FF);
        back.setTextSize(16f);
        back.setTypeface(UiHelpers.iosFontMedium());
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        root.addView(back);

        TextView title = new TextView(this);
        title.setText("Settings");
        title.setTextColor(Color.WHITE);
        title.setTextSize(34f);
        title.setTypeface(UiHelpers.iosFont(true));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = UiHelpers.dp(this, 6);
        tlp.bottomMargin = UiHelpers.dp(this, 16);
        root.addView(title, tlp);

        // Device Banner
        LinearLayout banner = makeGroup();
        TextView devTitle = new TextView(this);
        devTitle.setText("iPhone 18 Pro Max UI");
        devTitle.setTextColor(Color.WHITE);
        devTitle.setTextSize(18f);
        devTitle.setTypeface(UiHelpers.iosFont(true));
        banner.addView(devTitle);
        TextView devSub = new TextView(this);
        devSub.setText("Liquid Glass Mode · Safe Android Overlay · Zero data deleted");
        devSub.setTextColor(0xFF98989F);
        devSub.setTextSize(12.5f);
        banner.addView(devSub);
        root.addView(banner, groupLp(0));

        // Toggles group
        LinearLayout toggles = makeGroup();
        addToggleRow(toggles, "New iPhone Boot Animation", AppPrefs.isBootAnimEnabled(this),
                new ToggleCb() { @Override public void onChange(boolean v) { AppPrefs.setBootAnimEnabled(IosSettingsActivity.this, v); } });
        addDivider(toggles);
        addToggleRow(toggles, "Lock Screen with Face ID", AppPrefs.isLockScreenEnabled(this),
                new ToggleCb() { @Override public void onChange(boolean v) { AppPrefs.setLockScreenEnabled(IosSettingsActivity.this, v); } });
        addDivider(toggles);
        addToggleRow(toggles, "Dynamic Island Pill", AppPrefs.isDynamicIslandEnabled(this),
                new ToggleCb() { @Override public void onChange(boolean v) { AppPrefs.setDynamicIslandEnabled(IosSettingsActivity.this, v); } });
        addDivider(toggles);
        addToggleRow(toggles, "Haptic Feedback", AppPrefs.isHapticsEnabled(this),
                new ToggleCb() { @Override public void onChange(boolean v) { AppPrefs.setHapticsEnabled(IosSettingsActivity.this, v); } });
        addDivider(toggles);
        addToggleRow(toggles, "Ultra Liquid Glass", AppPrefs.isUltraGlass(this),
                new ToggleCb() { @Override public void onChange(boolean v) { AppPrefs.setUltraGlass(IosSettingsActivity.this, v); } });
        root.addView(toggles, groupLp(16));

        // Actions group
        LinearLayout actions = makeGroup();
        addActionRow(actions, "Switch Wallpaper (" + ThemeEngine.WALLPAPER_NAMES[AppPrefs.getWallpaperIndex(this) % ThemeEngine.WALLPAPER_NAMES.length] + ")",
                0xFF0A84FF, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int next = (AppPrefs.getWallpaperIndex(IosSettingsActivity.this) + 1) % ThemeEngine.WALLPAPER_NAMES.length;
                AppPrefs.setWallpaperIndex(IosSettingsActivity.this, next);
                Toast.makeText(IosSettingsActivity.this,
                        "Wallpaper: " + ThemeEngine.WALLPAPER_NAMES[next], Toast.LENGTH_SHORT).show();
                recreate();
            }
        });
        addDivider(actions);
        addActionRow(actions, "Replay New iPhone Boot Animation", 0xFF34C759, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(IosSettingsActivity.this, BootActivity.class));
            }
        });
        addDivider(actions);
        addActionRow(actions, "Default Home App Picker", 0xFFFFFFFF, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.openHomeSettings(IosSettingsActivity.this);
            }
        });
        addDivider(actions);
        addActionRow(actions, "Open Phone Android Settings", 0xFF98989F, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Settings.ACTION_SETTINGS));
                } catch (Exception ignored) {}
            }
        });
        root.addView(actions, groupLp(16));

        // Danger / OFF section
        LinearLayout offGroup = makeGroup();
        addActionRow(offGroup, "Switch OFF & Erase Apple UI", 0xFFFF453A, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmErase();
            }
        });
        root.addView(offGroup, groupLp(20));

        scroll.addView(root);
        setContentView(scroll);
        UiHelpers.enableEdgeToEdge(this, true);
    }

    private interface ToggleCb { void onChange(boolean v); }

    private LinearLayout makeGroup() {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(UiHelpers.dp(this, 16), UiHelpers.dp(this, 12),
                UiHelpers.dp(this, 16), UiHelpers.dp(this, 12));
        ll.setBackground(ThemeEngine.solidCard(this, 0xFF1C1C1E, 18f, 0x1AFFFFFF));
        return ll;
    }

    private LinearLayout.LayoutParams groupLp(int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = UiHelpers.dp(this, topDp);
        return lp;
    }

    private void addDivider(LinearLayout parent) {
        View d = new View(this);
        d.setBackgroundColor(0x22FFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1);
        lp.topMargin = UiHelpers.dp(this, 10);
        lp.bottomMargin = UiHelpers.dp(this, 10);
        parent.addView(d, lp);
    }

    private void addToggleRow(LinearLayout parent, String label, boolean checked, final ToggleCb cb) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(15.5f);
        row.addView(tv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        final Switch sw = new Switch(this);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                UiHelpers.hapticTap(sw);
                cb.onChange(isChecked);
            }
        });
        row.addView(sw);
        parent.addView(row);
    }

    private void addActionRow(LinearLayout parent, String label, int color, View.OnClickListener l) {
        TextView tv = new TextView(this);
        tv.setText(label + "  ›");
        tv.setTextColor(color);
        tv.setTextSize(15.5f);
        tv.setTypeface(UiHelpers.iosFontMedium());
        tv.setPadding(0, UiHelpers.dp(this, 4), 0, UiHelpers.dp(this, 4));
        tv.setOnClickListener(l);
        parent.addView(tv);
    }

    private void confirmErase() {
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Erase Apple UI?")
                .setMessage("This turns OFF the iPhone 18 Pro Max UI and resets this app's Apple theme settings.\n\nNone of your apps, photos, contacts, or personal data will be deleted.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Switch OFF & Erase", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        UiHelpers.switchOffAndErase(IosSettingsActivity.this);
                        Toast.makeText(IosSettingsActivity.this,
                                "Apple UI erased. Original Android UI restored.", Toast.LENGTH_LONG).show();
                        Intent i = new Intent(IosSettingsActivity.this, MainActivity.class);
                        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                        UiHelpers.exitToAndroidHome(IosSettingsActivity.this);
                        finishAffinity();
                    }
                })
                .show();
    }
}
