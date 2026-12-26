package com.iphone18.promax.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.CompoundButton;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Main Control Hub APK Screen.
 * Gives the user a huge instant ON/OFF switch, a safe "Erase Apple UI" button,
 * live wallpaper previews, boot animation toggle, and optional Default Home / Dynamic Island setup.
 */
public class MainActivity extends Activity {
    private TextView statusPill;
    private TextView statusTitle;
    private TextView statusSubtitle;
    private Switch masterSwitch;
    private TextView launchBtn;
    private Switch floatingSwitch;
    private boolean updatingSwitch = false;
    private LinearLayout wallpaperStrip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            buildMainUi();
            UiHelpers.enableEdgeToEdge(this, false);
        } catch (Throwable t) {
            TextView err = new TextView(this);
            err.setBackgroundColor(Color.BLACK);
            err.setTextColor(Color.WHITE);
            err.setPadding(48, 96, 48, 48);
            err.setTextSize(14f);
            err.setTextIsSelectable(true);
            err.setText("Startup error:\n\n" + android.util.Log.getStackTraceString(t));
            setContentView(err);
        }
    }

    private void buildMainUi() {
        // Pre-warm app list in background so turning ON feels instantaneous
        AppRepository.loadAppsAsync(this, new AppRepository.Callback() {
            @Override public void onAppsLoaded(java.util.List<AppInfo> apps) {}
        });

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF09090D);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int topPad = Math.max(UiHelpers.dp(this, 48), UiHelpers.getStatusBarHeight(this) + UiHelpers.dp(this, 16));
        root.setPadding(UiHelpers.dp(this, 18), topPad, UiHelpers.dp(this, 18), UiHelpers.dp(this, 36));

        // Top Eyebrow & Title
        TextView eyebrow = new TextView(this);
        eyebrow.setText("PRO TITANIUM EDITION");
        eyebrow.setTextColor(0xFFE5C491);
        eyebrow.setTextSize(11f);
        eyebrow.setTypeface(UiHelpers.iosFont(true));
        eyebrow.setLetterSpacing(0.16f);
        root.addView(eyebrow);

        TextView headline = new TextView(this);
        headline.setText("iPhone 18 Pro Max UI");
        headline.setTextColor(Color.WHITE);
        headline.setTextSize(30f);
        headline.setTypeface(UiHelpers.iosFont(true));
        root.addView(headline);

        TextView safety = new TextView(this);
        safety.setText("✓  0 apps deleted  ·  0 data removed  ·  Safe Android layer");
        safety.setTextColor(0xFF34C759);
        safety.setTextSize(12.5f);
        safety.setTypeface(UiHelpers.iosFontMedium());
        LinearLayout.LayoutParams sflp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sflp.topMargin = UiHelpers.dp(this, 4);
        sflp.bottomMargin = UiHelpers.dp(this, 18);
        root.addView(safety, sflp);

        // Hero Master ON/OFF Card
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(UiHelpers.dp(this, 20), UiHelpers.dp(this, 20),
                UiHelpers.dp(this, 20), UiHelpers.dp(this, 20));
        GradientDrawable heroBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF231C18, 0xFF15151C, 0xFF0E1626});
        heroBg.setCornerRadius(UiHelpers.dpf(this, 26f));
        heroBg.setStroke(Math.max(1, UiHelpers.dp(this, 1)), 0x33E5C491);
        hero.setBackground(heroBg);

        LinearLayout statusRow = new LinearLayout(this);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);

        statusPill = new TextView(this);
        statusPill.setTextSize(11f);
        statusPill.setTypeface(UiHelpers.iosFont(true));
        statusPill.setPadding(UiHelpers.dp(this, 10), UiHelpers.dp(this, 4),
                UiHelpers.dp(this, 10), UiHelpers.dp(this, 4));
        statusRow.addView(statusPill);

        View spacer = new View(this);
        statusRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        masterSwitch = new Switch(this);
        masterSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (updatingSwitch) return;
                UiHelpers.hapticSoft(MainActivity.this);
                if (isChecked) {
                    turnOnIphoneUi();
                } else {
                    turnOffKeepPrefs();
                }
            }
        });
        statusRow.addView(masterSwitch);
        hero.addView(statusRow);

        statusTitle = new TextView(this);
        statusTitle.setTextColor(Color.WHITE);
        statusTitle.setTextSize(22f);
        statusTitle.setTypeface(UiHelpers.iosFont(true));
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        stlp.topMargin = UiHelpers.dp(this, 14);
        hero.addView(statusTitle, stlp);

        statusSubtitle = new TextView(this);
        statusSubtitle.setTextColor(0xFFB5B5BE);
        statusSubtitle.setTextSize(13.5f);
        LinearLayout.LayoutParams sslp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sslp.topMargin = UiHelpers.dp(this, 4);
        sslp.bottomMargin = UiHelpers.dp(this, 18);
        hero.addView(statusSubtitle, sslp);

        // Big glowing TURN ON button
        launchBtn = new TextView(this);
        launchBtn.setText("⏻   Turn ON iPhone 18 Pro Max");
        launchBtn.setTextColor(Color.WHITE);
        launchBtn.setTextSize(16f);
        launchBtn.setTypeface(UiHelpers.iosFont(true));
        launchBtn.setGravity(Gravity.CENTER);
        launchBtn.setPadding(UiHelpers.dp(this, 16), UiHelpers.dp(this, 15),
                UiHelpers.dp(this, 16), UiHelpers.dp(this, 15));
        launchBtn.setBackground(ThemeEngine.pill(this, 0xFF34C759, 0x44FFFFFF));
        launchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticSoft(MainActivity.this);
                UiHelpers.bounceTap(v);
                turnOnIphoneUi();
            }
        });
        hero.addView(launchBtn);

        // Distinct Red SWITCH OFF & ERASE APPLE UI button
        TextView eraseBtn = new TextView(this);
        eraseBtn.setText("✕   Switch OFF & Erase Apple UI");
        eraseBtn.setTextColor(0xFFFF6961);
        eraseBtn.setTextSize(14.5f);
        eraseBtn.setTypeface(UiHelpers.iosFont(true));
        eraseBtn.setGravity(Gravity.CENTER);
        eraseBtn.setPadding(UiHelpers.dp(this, 16), UiHelpers.dp(this, 13),
                UiHelpers.dp(this, 16), UiHelpers.dp(this, 13));
        eraseBtn.setBackground(ThemeEngine.pill(this, 0x2EFF453A, 0x66FF453A));
        eraseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                confirmEraseAppleUi();
            }
        });
        LinearLayout.LayoutParams eblp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        eblp.topMargin = UiHelpers.dp(this, 10);
        hero.addView(eraseBtn, eblp);

        root.addView(hero);

        // Wallpaper Picker section
        root.addView(sectionHeader("PRO WALLPAPERS"));
        HorizontalScrollView hScroll = new HorizontalScrollView(this);
        hScroll.setHorizontalScrollBarEnabled(false);
        wallpaperStrip = new LinearLayout(this);
        wallpaperStrip.setOrientation(LinearLayout.HORIZONTAL);
        hScroll.addView(wallpaperStrip);
        root.addView(hScroll);
        buildWallpaperStrip();

        // Features card
        root.addView(sectionHeader("iPHONE 18 EXPERIENCE"));
        LinearLayout features = makeCard();
        addToggleRow(features, "New iPhone Boot Animation",
                "Plays glowing startup logo & cursive \"hello\"",
                AppPrefs.isBootAnimEnabled(this), new ToggleCb() {
                    @Override public void onChange(boolean v) { AppPrefs.setBootAnimEnabled(MainActivity.this, v); }
                });
        addDivider(features);
        addToggleRow(features, "Lock Screen with Face ID",
                "Depth clock, torch/camera, swipe to unlock",
                AppPrefs.isLockScreenEnabled(this), new ToggleCb() {
                    @Override public void onChange(boolean v) { AppPrefs.setLockScreenEnabled(MainActivity.this, v); }
                });
        addDivider(features);
        addToggleRow(features, "Dynamic Island Pill",
                "Interactive top pill with quick controls",
                AppPrefs.isDynamicIslandEnabled(this), new ToggleCb() {
                    @Override public void onChange(boolean v) { AppPrefs.setDynamicIslandEnabled(MainActivity.this, v); }
                });
        addDivider(features);
        floatingSwitch = addToggleRow(features, "Floating Island Outside Launcher",
                "Optional overlay over other apps (needs permission)",
                AppPrefs.isFloatingIslandEnabled(this), new ToggleCb() {
                    @Override public void onChange(boolean v) { handleFloatingIslandToggle(v); }
                });
        addDivider(features);
        addToggleRow(features, "Liquid Glass Haptics",
                "Crisp tactile feedback on taps & switches",
                AppPrefs.isHapticsEnabled(this), new ToggleCb() {
                    @Override public void onChange(boolean v) { AppPrefs.setHapticsEnabled(MainActivity.this, v); }
                });
        root.addView(features);

        // Quick Actions card
        root.addView(sectionHeader("LAUNCHER & SYSTEM"));
        LinearLayout sysCard = makeCard();
        addActionRow(sysCard, "Set as Default Home Launcher",
                "Keep pressing Home inside iPhone 18 UI", 0xFF0A84FF, new View.OnClickListener() {
                    @Override public void onClick(View v) { UiHelpers.openHomeSettings(MainActivity.this); }
                });
        addDivider(sysCard);
        addActionRow(sysCard, "Restore Original Android Launcher",
                "Pick your phone's default launcher anytime", 0xFFE5C491, new View.OnClickListener() {
                    @Override public void onClick(View v) { UiHelpers.openHomeSettings(MainActivity.this); }
                });
        addDivider(sysCard);
        addActionRow(sysCard, "Preview Boot Sequence Only",
                "Watch the new-phone startup animation now", 0xFF34C759, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        startActivity(new Intent(MainActivity.this, BootActivity.class));
                    }
                });
        addDivider(sysCard);
        addActionRow(sysCard, "Open iPhone Calculator",
                "Matte dark iOS calculator mini-app", Color.WHITE, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        startActivity(new Intent(MainActivity.this, CalculatorActivity.class));
                    }
                });
        root.addView(sysCard);

        // Honest note card
        TextView note = new TextView(this);
        note.setText("How it works: On Android, apps run safely without root. This APK gives you a full iPhone 18 Pro Max launcher, boot sequence, Lock Screen, Dynamic Island, Control Center, App Library, Spotlight, Calculator & Clock. None of your installed apps, photos, or data are ever deleted.");
        note.setTextColor(0xFF7D7D85);
        note.setTextSize(12f);
        note.setLineSpacing(UiHelpers.dpf(this, 3), 1f);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = UiHelpers.dp(this, 18);
        root.addView(note, nlp);

        scroll.addView(root);
        setContentView(scroll);
        refreshStateUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (masterSwitch == null) return;
        refreshStateUi();
        if (floatingSwitch != null) {
            updatingSwitch = true;
            floatingSwitch.setChecked(AppPrefs.isFloatingIslandEnabled(this) && UiHelpers.canDrawOverlays(this));
            updatingSwitch = false;
        }
    }

    private void refreshStateUi() {
        if (masterSwitch == null || statusPill == null) return;
        boolean on = AppPrefs.isUiEnabled(this);
        updatingSwitch = true;
        masterSwitch.setChecked(on);
        updatingSwitch = false;

        if (on) {
            statusPill.setText("●  ACTIVE");
            statusPill.setTextColor(0xFF34C759);
            statusPill.setBackground(ThemeEngine.pill(this, 0x2634C759, 0x5534C759));
            statusTitle.setText("iPhone 18 Pro Max is ON");
            statusSubtitle.setText("Your Liquid Glass UI is ready. Flip the switch or erase anytime.");
            launchBtn.setText("Open iPhone 18 Pro Max  ›");
            launchBtn.setBackground(ThemeEngine.pill(this, 0xFF0A84FF, 0x44FFFFFF));
        } else {
            statusPill.setText("○  STANDBY");
            statusPill.setTextColor(0xFF98989F);
            statusPill.setBackground(ThemeEngine.pill(this, 0x22FFFFFF, 0x33FFFFFF));
            statusTitle.setText("Original Android UI Active");
            statusSubtitle.setText("Turn ON to boot up like a brand new iPhone 18 Pro Max.");
            launchBtn.setText("⏻   Turn ON iPhone 18 Pro Max");
            launchBtn.setBackground(ThemeEngine.pill(this, 0xFF34C759, 0x44FFFFFF));
        }
    }

    private void turnOnIphoneUi() {
        AppPrefs.setUiEnabled(this, true);
        if (AppPrefs.isFloatingIslandEnabled(this) && UiHelpers.canDrawOverlays(this)) {
            startServiceSafe();
        }
        refreshStateUi();
        Intent next = AppPrefs.isBootAnimEnabled(this)
                ? new Intent(this, BootActivity.class)
                : new Intent(this, LauncherActivity.class);
        startActivity(next);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void turnOffKeepPrefs() {
        AppPrefs.setUiEnabled(this, false);
        try { stopService(new Intent(this, DynamicIslandService.class)); } catch (Exception ignored) {}
        refreshStateUi();
        Toast.makeText(this, "iPhone UI turned OFF. Your apps & data are untouched.", Toast.LENGTH_SHORT).show();
    }

    private void confirmEraseAppleUi() {
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Erase Apple UI?")
                .setMessage("This turns OFF the iPhone 18 Pro Max UI, stops any floating Dynamic Island overlay, and wipes this app's Apple UI theme settings.\n\n• Zero apps deleted\n• Zero photos, files, or data removed\n• Returns cleanly to your Android UI")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Erase Apple UI", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        UiHelpers.switchOffAndErase(MainActivity.this);
                        refreshStateUi();
                        buildWallpaperStrip();
                        if (floatingSwitch != null) {
                            updatingSwitch = true;
                            floatingSwitch.setChecked(false);
                            updatingSwitch = false;
                        }
                        Toast.makeText(MainActivity.this,
                                "Apple UI erased cleanly! Returning to Android.", Toast.LENGTH_LONG).show();
                        UiHelpers.exitToAndroidHome(MainActivity.this);
                    }
                })
                .show();
    }

    private void handleFloatingIslandToggle(boolean enable) {
        if (enable) {
            if (!UiHelpers.canDrawOverlays(this)) {
                AppPrefs.setFloatingIslandEnabled(this, true);
                Toast.makeText(this, "Allow \"Display over other apps\" to float Dynamic Island", Toast.LENGTH_LONG).show();
                UiHelpers.openOverlaySettings(this);
                return;
            }
            AppPrefs.setFloatingIslandEnabled(this, true);
            startServiceSafe();
        } else {
            AppPrefs.setFloatingIslandEnabled(this, false);
            try { stopService(new Intent(this, DynamicIslandService.class)); } catch (Exception ignored) {}
        }
    }

    private void startServiceSafe() {
        try {
            Intent svc = new Intent(this, DynamicIslandService.class);
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                startForegroundService(svc);
            } else {
                startService(svc);
            }
        } catch (Exception ignored) {}
    }

    private void buildWallpaperStrip() {
        wallpaperStrip.removeAllViews();
        int selected = AppPrefs.getWallpaperIndex(this) % ThemeEngine.WALLPAPER_NAMES.length;
        for (int i = 0; i < ThemeEngine.WALLPAPER_NAMES.length; i++) {
            final int idx = i;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(UiHelpers.dp(this, 4), UiHelpers.dp(this, 4),
                    UiHelpers.dp(this, 4), UiHelpers.dp(this, 8));
            card.setBackground(ThemeEngine.solidCard(this,
                    i == selected ? 0xFF2C2C34 : 0xFF16161B, 18f,
                    i == selected ? 0xFFE5C491 : 0x22FFFFFF));

            ImageView thumb = new ImageView(this);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            android.graphics.Bitmap raw = android.graphics.Bitmap.createBitmap(120, 200, android.graphics.Bitmap.Config.ARGB_8888);
            ThemeEngine.drawWallpaper(new android.graphics.Canvas(raw), 120, 200, i);
            thumb.setImageBitmap(raw);
            thumb.setClipToOutline(true);
            thumb.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View view, android.graphics.Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), UiHelpers.dpf(MainActivity.this, 14f));
                }
            });
            card.addView(thumb, new LinearLayout.LayoutParams(UiHelpers.dp(this, 78), UiHelpers.dp(this, 126)));

            TextView name = new TextView(this);
            name.setText(ThemeEngine.WALLPAPER_NAMES[i].split(" ")[0]);
            name.setTextColor(i == selected ? Color.WHITE : 0xFF98989F);
            name.setTextSize(11.5f);
            name.setTypeface(UiHelpers.iosFontMedium());
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = UiHelpers.dp(this, 6);
            card.addView(name, nlp);

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    UiHelpers.hapticTap(v);
                    AppPrefs.setWallpaperIndex(MainActivity.this, idx);
                    ThemeEngine.clearCache();
                    buildWallpaperStrip();
                }
            });

            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = UiHelpers.dp(this, 10);
            wallpaperStrip.addView(card, clp);
        }
    }

    private TextView sectionHeader(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(0xFF98989F);
        tv.setTextSize(11.5f);
        tv.setTypeface(UiHelpers.iosFont(true));
        tv.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = UiHelpers.dp(this, 22);
        lp.bottomMargin = UiHelpers.dp(this, 8);
        lp.leftMargin = UiHelpers.dp(this, 4);
        tv.setLayoutParams(lp);
        return tv;
    }

    private LinearLayout makeCard() {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(UiHelpers.dp(this, 16), UiHelpers.dp(this, 12),
                UiHelpers.dp(this, 16), UiHelpers.dp(this, 12));
        ll.setBackground(ThemeEngine.solidCard(this, 0xFF17171C, 22f, 0x1EFFFFFF));
        return ll;
    }

    private void addDivider(LinearLayout parent) {
        View d = new View(this);
        d.setBackgroundColor(0x1EFFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1);
        lp.topMargin = UiHelpers.dp(this, 10);
        lp.bottomMargin = UiHelpers.dp(this, 10);
        parent.addView(d, lp);
    }

    private interface ToggleCb { void onChange(boolean v); }

    private Switch addToggleRow(LinearLayout parent, String title, String sub, boolean checked, final ToggleCb cb) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout txt = new LinearLayout(this);
        txt.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(Color.WHITE);
        t.setTextSize(15f);
        t.setTypeface(UiHelpers.iosFontMedium());
        txt.addView(t);

        TextView s = new TextView(this);
        s.setText(sub);
        s.setTextColor(0xFF8E8E95);
        s.setTextSize(11.5f);
        txt.addView(s);

        row.addView(txt, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Switch sw = new Switch(this);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (updatingSwitch) return;
                UiHelpers.hapticTap(buttonView);
                cb.onChange(isChecked);
            }
        });
        row.addView(sw);
        parent.addView(row);
        return sw;
    }

    private void addActionRow(LinearLayout parent, String title, String sub, int color, View.OnClickListener l) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setOnClickListener(l);

        LinearLayout txt = new LinearLayout(this);
        txt.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(color);
        t.setTextSize(15f);
        t.setTypeface(UiHelpers.iosFontMedium());
        txt.addView(t);

        TextView s = new TextView(this);
        s.setText(sub);
        s.setTextColor(0xFF8E8E95);
        s.setTextSize(11.5f);
        txt.addView(s);

        row.addView(txt, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(this);
        chevron.setText("›");
        chevron.setTextColor(0x66FFFFFF);
        chevron.setTextSize(22f);
        row.addView(chevron);
        parent.addView(row);
    }
}
