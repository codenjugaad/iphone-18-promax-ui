package com.iphone18.promax.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Full iPhone 18 Pro Max Home Screen Launcher.
 * Shows every real installed Android app in iOS squircles without deleting or altering any app or data.
 */
public class LauncherActivity extends Activity {
    private FrameLayout root;
    private ImageView wallpaperView;
    private StatusBarView statusBar;
    private DynamicIslandView dynamicIsland;
    private SpringPagerView pager;
    private LinearLayout dotsRow;
    private LinearLayout dock;
    private ControlCenterOverlay controlCenter;
    private SpotlightOverlay spotlight;
    private LockScreenOverlay lockScreen;
    private TextView widgetTime;
    private TextView widgetDate;
    private TextView widgetBat;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat wTimeFmt = new SimpleDateFormat("h:mm", Locale.getDefault());
    private final SimpleDateFormat wDateFmt = new SimpleDateFormat("EEE, MMM d", Locale.getDefault());
    private List<AppInfo> loadedApps;
    private float gestureDownX = 0f;
    private float gestureDownY = 0f;
    private boolean gestureTriggered = false;
    private int lastWallpaper = -1;

    private final Runnable clockTicker = new Runnable() {
        @Override
        public void run() {
            updateWidgetClock();
            handler.postDelayed(this, 10000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiHelpers.enableEdgeToEdge(this, true);

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        // 1. Live Procedural Flagship Wallpaper
        wallpaperView = new ImageView(this);
        wallpaperView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(wallpaperView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        refreshWallpaper();

        // 2. Paged Home Screen container
        pager = new SpringPagerView(this);
        pager.setPageListener(new SpringPagerView.PageListener() {
            @Override
            public void onPageChanged(int page) {
                updateDots(page);
            }
        });
        FrameLayout.LayoutParams pagerLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
        root.addView(pager, pagerLp);

        // 3. Bottom Search Pill + Dots + Liquid Glass Dock + Home Bar
        LinearLayout bottomStack = new LinearLayout(this);
        bottomStack.setOrientation(LinearLayout.VERTICAL);
        bottomStack.setGravity(Gravity.CENTER_HORIZONTAL);
        bottomStack.setPadding(UiHelpers.dp(this, 16), 0, UiHelpers.dp(this, 16), UiHelpers.dp(this, 10));

        dotsRow = new LinearLayout(this);
        dotsRow.setOrientation(LinearLayout.HORIZONTAL);
        dotsRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams drLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, UiHelpers.dp(this, 16));
        bottomStack.addView(dotsRow, drLp);

        TextView searchPill = new TextView(this);
        searchPill.setText("⌕  Search");
        searchPill.setTextColor(0xEEFFFFFF);
        searchPill.setTextSize(12.5f);
        searchPill.setTypeface(UiHelpers.iosFontMedium());
        searchPill.setGravity(Gravity.CENTER);
        searchPill.setPadding(UiHelpers.dp(this, 16), UiHelpers.dp(this, 6),
                UiHelpers.dp(this, 16), UiHelpers.dp(this, 6));
        searchPill.setBackground(ThemeEngine.glassCard(this, 999f, true, true));
        searchPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                spotlight.show();
            }
        });
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        spLp.topMargin = UiHelpers.dp(this, 4);
        spLp.bottomMargin = UiHelpers.dp(this, 12);
        bottomStack.addView(searchPill, spLp);

        dock = buildDock();
        bottomStack.addView(dock, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, UiHelpers.dp(this, 88)));

        View homeBar = new View(this);
        homeBar.setBackground(ThemeEngine.pill(this, 0xCCFFFFFF, 0));
        LinearLayout.LayoutParams hbLp = new LinearLayout.LayoutParams(
                UiHelpers.dp(this, 134), UiHelpers.dp(this, 5));
        hbLp.topMargin = UiHelpers.dp(this, 10);
        bottomStack.addView(homeBar, hbLp);

        root.addView(bottomStack, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        // 4. Custom iOS Status Bar
        statusBar = new StatusBarView(this);
        FrameLayout.LayoutParams sbLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, UiHelpers.dp(this, 44), Gravity.TOP);
        sbLp.topMargin = UiHelpers.dp(this, 6);
        root.addView(statusBar, sbLp);

        // 5. Interactive Dynamic Island
        dynamicIsland = new DynamicIslandView(this);
        dynamicIsland.setListener(new DynamicIslandView.Listener() {
            @Override
            public void onControlCenterRequested() {
                controlCenter.show();
            }

            @Override
            public void onExitUiRequested() {
                showExitOrEraseDialog();
            }

            @Override
            public void onTorchToggled(boolean on) {
                controlCenter.updateTorchTile(on);
            }
        });
        FrameLayout.LayoutParams diLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        diLp.topMargin = UiHelpers.dp(this, 11);
        root.addView(dynamicIsland, diLp);
        dynamicIsland.setVisibility(AppPrefs.isDynamicIslandEnabled(this) ? View.VISIBLE : View.GONE);

        // 6. Overlays: Spotlight, Control Center, Lock Screen
        spotlight = new SpotlightOverlay(this);
        spotlight.setListener(new SpotlightOverlay.Listener() {
            @Override
            public void onAppSelected(AppInfo app) {
                launchAppInfo(app);
            }
        });
        root.addView(spotlight, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        controlCenter = new ControlCenterOverlay(this);
        controlCenter.setListener(new ControlCenterOverlay.Listener() {
            @Override
            public void onExitUiRequested() {
                showExitOrEraseDialog();
            }

            @Override
            public void onWallpaperCycled() {
                refreshWallpaper();
                dynamicIsland.flashMessage(ThemeEngine.WALLPAPER_NAMES[AppPrefs.getWallpaperIndex(LauncherActivity.this) % ThemeEngine.WALLPAPER_NAMES.length].split(" ")[0]);
            }

            @Override
            public void onLockRequested() {
                lockScreen.show();
                statusBar.setShowClock(false);
            }

            @Override
            public void onTorchToggled(boolean on) {
                dynamicIsland.updateTorchChip(on);
                dynamicIsland.flashMessage(on ? "Flash ON" : "Flash OFF");
            }
        });
        root.addView(controlCenter, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        lockScreen = new LockScreenOverlay(this);
        lockScreen.setListener(new LockScreenOverlay.Listener() {
            @Override
            public void onUnlocked() {
                statusBar.setShowClock(true);
            }
        });
        boolean showLockOnLaunch = getIntent().getBooleanExtra("from_boot", false)
                && AppPrefs.isLockScreenEnabled(this);
        lockScreen.setVisibility(showLockOnLaunch ? View.VISIBLE : View.GONE);
        statusBar.setShowClock(!showLockOnLaunch);
        root.addView(lockScreen, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // Top-right tap zone to open Control Center effortlessly
        View ccTapZone = new View(this);
        ccTapZone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                controlCenter.show();
            }
        });
        FrameLayout.LayoutParams czLp = new FrameLayout.LayoutParams(
                UiHelpers.dp(this, 108), UiHelpers.dp(this, 52), Gravity.TOP | Gravity.END);
        root.addView(ccTapZone, czLp);

        setContentView(root);

        // Load real installed apps async for instant startup
        AppRepository.loadAppsAsync(this, new AppRepository.Callback() {
            @Override
            public void onAppsLoaded(List<AppInfo> apps) {
                loadedApps = apps;
                spotlight.setApps(apps);
                buildPages(apps);
            }
        });

        if (getIntent().getBooleanExtra("open_cc", false)) {
            root.post(new Runnable() {
                @Override
                public void run() {
                    controlCenter.show();
                }
            });
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent.getBooleanExtra("from_boot", false) && AppPrefs.isLockScreenEnabled(this)) {
            lockScreen.show();
            statusBar.setShowClock(false);
        }
        if (intent.getBooleanExtra("open_cc", false)) {
            controlCenter.show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AppPrefs.isUiEnabled(this)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        UiHelpers.enableEdgeToEdge(this, true);
        refreshWallpaper();
        dynamicIsland.setVisibility(AppPrefs.isDynamicIslandEnabled(this) ? View.VISIBLE : View.GONE);
        statusBar.refreshStatus();
        handler.post(clockTicker);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(clockTicker);
        super.onPause();
    }

    private void refreshWallpaper() {
        int idx = AppPrefs.getWallpaperIndex(this);
        if (idx == lastWallpaper && wallpaperView.getDrawable() != null) return;
        lastWallpaper = idx;
        DisplayMetrics dm = getResources().getDisplayMetrics();
        wallpaperView.setImageBitmap(ThemeEngine.getWallpaperBitmap(idx, dm.widthPixels, dm.heightPixels));
    }

    private void updateWidgetClock() {
        Date now = new Date();
        if (widgetTime != null) widgetTime.setText(wTimeFmt.format(now));
        if (widgetDate != null) widgetDate.setText(wDateFmt.format(now));
        if (widgetBat != null) {
            int pct = UiHelpers.getBatteryPercent(this);
            boolean chg = UiHelpers.isCharging(this);
            widgetBat.setText(pct + "%" + (chg ? " ⚡" : ""));
        }
    }

    private LinearLayout buildDock() {
        LinearLayout d = new LinearLayout(this);
        d.setOrientation(LinearLayout.HORIZONTAL);
        d.setGravity(Gravity.CENTER);
        d.setPadding(UiHelpers.dp(this, 10), UiHelpers.dp(this, 10),
                UiHelpers.dp(this, 10), UiHelpers.dp(this, 10));
        d.setBackground(ThemeEngine.glassCard(this, 32f, true, AppPrefs.isUltraGlass(this)));

        int size = UiHelpers.dp(this, 60);
        addDockIcon(d, ThemeEngine.createIosPhoneIcon(size), "Phone", new View.OnClickListener() {
            @Override public void onClick(View v) { UiHelpers.openDialer(LauncherActivity.this); }
        });
        addDockIcon(d, ThemeEngine.createIosMessagesIcon(size), "Messages", new View.OnClickListener() {
            @Override public void onClick(View v) { UiHelpers.openMessages(LauncherActivity.this); }
        });
        addDockIcon(d, ThemeEngine.createIosSafariIcon(size), "Safari", new View.OnClickListener() {
            @Override public void onClick(View v) { UiHelpers.openBrowser(LauncherActivity.this, "https://www.google.com"); }
        });
        addDockIcon(d, ThemeEngine.createIosCameraIcon(size), "Camera", new View.OnClickListener() {
            @Override public void onClick(View v) { UiHelpers.openCamera(LauncherActivity.this); }
        });
        return d;
    }

    private void addDockIcon(LinearLayout parent, android.graphics.Bitmap bmp, String desc, final View.OnClickListener onClick) {
        FrameLayout wrap = new FrameLayout(this);
        ImageView iv = new ImageView(this);
        iv.setImageBitmap(bmp);
        iv.setContentDescription(desc);
        wrap.addView(iv, new FrameLayout.LayoutParams(
                UiHelpers.dp(this, 60), UiHelpers.dp(this, 60), Gravity.CENTER));
        wrap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                UiHelpers.bounceTap(v);
                onClick.onClick(v);
            }
        });
        parent.addView(wrap, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
    }

    private void buildPages(List<AppInfo> apps) {
        pager.removeAllViews();
        int idx = 0;

        // Page 0: Flagship Liquid Glass Widgets + first 12 apps
        LinearLayout page0 = new LinearLayout(this);
        page0.setOrientation(LinearLayout.VERTICAL);
        page0.setPadding(UiHelpers.dp(this, 16), UiHelpers.dp(this, 66),
                UiHelpers.dp(this, 16), UiHelpers.dp(this, 152));
        page0.addView(buildTopWidgetsRow());

        GridLayout grid0 = makeAppGrid();
        LinearLayout.LayoutParams g0lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        g0lp.topMargin = UiHelpers.dp(this, 18);
        int p0Count = Math.min(12, apps.size());
        for (int i = 0; i < p0Count; i++) {
            grid0.addView(makeAppTile(apps.get(idx++)), gridTileLp());
        }
        page0.addView(grid0, g0lp);
        pager.addView(page0);

        // Additional pages: 20 apps each (4x5)
        while (idx < apps.size()) {
            LinearLayout page = new LinearLayout(this);
            page.setOrientation(LinearLayout.VERTICAL);
            page.setPadding(UiHelpers.dp(this, 16), UiHelpers.dp(this, 68),
                    UiHelpers.dp(this, 16), UiHelpers.dp(this, 152));
            GridLayout grid = makeAppGrid();
            int end = Math.min(idx + 20, apps.size());
            while (idx < end) {
                grid.addView(makeAppTile(apps.get(idx++)), gridTileLp());
            }
            page.addView(grid);
            pager.addView(page);
        }

        // Final Page: App Library
        AppLibraryOverlay library = new AppLibraryOverlay(this);
        library.setPadding(UiHelpers.dp(this, 16), UiHelpers.dp(this, 64),
                UiHelpers.dp(this, 16), UiHelpers.dp(this, 152));
        library.setListener(new AppLibraryOverlay.Listener() {
            @Override
            public void onAppSelected(AppInfo app) {
                launchAppInfo(app);
            }

            @Override
            public void onSearchRequested() {
                spotlight.show();
            }
        });
        library.bindApps(apps);
        pager.addView(library);

        buildDots(pager.getPageCount());
        updateWidgetClock();
    }

    private LinearLayout buildTopWidgetsRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, UiHelpers.dp(this, 146));
        row.setLayoutParams(rlp);

        // Left Widget: Live Clock & Date Titanium Card
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setGravity(Gravity.CENTER_VERTICAL);
        left.setPadding(UiHelpers.dp(this, 18), UiHelpers.dp(this, 14),
                UiHelpers.dp(this, 14), UiHelpers.dp(this, 14));
        left.setBackground(ThemeEngine.glassCard(this, 26f, true, true));
        left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                UiHelpers.bounceTap(v);
                startActivity(new Intent(LauncherActivity.this, ClockActivity.class));
            }
        });

        TextView wTag = new TextView(this);
        wTag.setText("iPHONE 18 PRO MAX");
        wTag.setTextColor(0xFFE5C491);
        wTag.setTextSize(9.5f);
        wTag.setTypeface(UiHelpers.iosFont(true));
        wTag.setLetterSpacing(0.12f);
        left.addView(wTag);

        widgetTime = new TextView(this);
        widgetTime.setTextColor(Color.WHITE);
        widgetTime.setTextSize(42f);
        widgetTime.setTypeface(UiHelpers.iosFont(true));
        widgetTime.setIncludeFontPadding(false);
        left.addView(widgetTime);

        widgetDate = new TextView(this);
        widgetDate.setTextColor(0xD8FFFFFF);
        widgetDate.setTextSize(13.5f);
        widgetDate.setTypeface(UiHelpers.iosFontMedium());
        left.addView(widgetDate);

        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        llp.rightMargin = UiHelpers.dp(this, 8);
        row.addView(left, llp);

        // Right Widget: Battery + Safe Switch OFF Hub
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.CENTER_VERTICAL);
        right.setPadding(UiHelpers.dp(this, 18), UiHelpers.dp(this, 14),
                UiHelpers.dp(this, 14), UiHelpers.dp(this, 14));
        right.setBackground(ThemeEngine.glassCard(this, 26f, true, true));
        right.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                UiHelpers.bounceTap(v);
                startActivity(new Intent(LauncherActivity.this, MainActivity.class));
            }
        });

        TextView bLabel = new TextView(this);
        bLabel.setText("BATTERY");
        bLabel.setTextColor(0xFF34C759);
        bLabel.setTextSize(9.5f);
        bLabel.setTypeface(UiHelpers.iosFont(true));
        bLabel.setLetterSpacing(0.12f);
        right.addView(bLabel);

        widgetBat = new TextView(this);
        widgetBat.setText("100%");
        widgetBat.setTextColor(Color.WHITE);
        widgetBat.setTextSize(34f);
        widgetBat.setTypeface(UiHelpers.iosFont(true));
        right.addView(widgetBat);

        TextView offPill = new TextView(this);
        offPill.setText("Switch / OFF ›");
        offPill.setTextColor(Color.WHITE);
        offPill.setTextSize(11.5f);
        offPill.setTypeface(UiHelpers.iosFont(true));
        offPill.setGravity(Gravity.CENTER);
        offPill.setPadding(UiHelpers.dp(this, 10), UiHelpers.dp(this, 5),
                UiHelpers.dp(this, 10), UiHelpers.dp(this, 5));
        offPill.setBackground(ThemeEngine.pill(this, 0xCCFF453A, 0x33FFFFFF));
        offPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                showExitOrEraseDialog();
            }
        });
        LinearLayout.LayoutParams opLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        opLp.topMargin = UiHelpers.dp(this, 6);
        right.addView(offPill, opLp);

        LinearLayout.LayoutParams rrlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        rrlp.leftMargin = UiHelpers.dp(this, 8);
        row.addView(right, rrlp);

        return row;
    }

    private GridLayout makeAppGrid() {
        GridLayout g = new GridLayout(this);
        g.setColumnCount(4);
        return g;
    }

    private GridLayout.LayoutParams gridTileLp() {
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = UiHelpers.dp(this, 96);
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        return lp;
    }

    private LinearLayout makeAppTile(final AppInfo app) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);

        ImageView icon = new ImageView(this);
        icon.setImageBitmap(app.squircleIcon);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                UiHelpers.dp(this, 60), UiHelpers.dp(this, 60));
        tile.addView(icon, ilp);

        TextView label = new TextView(this);
        label.setText(app.label);
        label.setTextColor(0xF2FFFFFF);
        label.setTextSize(11.5f);
        label.setTypeface(UiHelpers.iosFontMedium());
        label.setSingleLine(true);
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        label.setGravity(Gravity.CENTER);
        label.setShadowLayer(8f, 0f, 2f, 0xBB000000);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        llp.topMargin = UiHelpers.dp(this, 5);
        llp.leftMargin = UiHelpers.dp(this, 4);
        llp.rightMargin = UiHelpers.dp(this, 4);
        tile.addView(label, llp);

        tile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                UiHelpers.bounceTap(v);
                launchAppInfo(app);
            }
        });

        tile.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                UiHelpers.hapticSoft(LauncherActivity.this);
                showAppMenu(app);
                return true;
            }
        });
        return tile;
    }

    private void showAppMenu(final AppInfo app) {
        if (app.type != AppInfo.TYPE_REAL_APP) {
            launchAppInfo(app);
            return;
        }
        String[] options = {"Open " + app.label, "App Info (Safe)"};
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(app.label)
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) launchAppInfo(app);
                        else UiHelpers.openAppInfo(LauncherActivity.this, app.packageName);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void launchAppInfo(AppInfo app) {
        if (app == null) return;
        switch (app.type) {
            case AppInfo.TYPE_BUILTIN_CALCULATOR:
                startActivity(new Intent(this, CalculatorActivity.class));
                return;
            case AppInfo.TYPE_BUILTIN_CLOCK:
                startActivity(new Intent(this, ClockActivity.class));
                return;
            case AppInfo.TYPE_BUILTIN_SETTINGS:
                startActivity(new Intent(this, IosSettingsActivity.class));
                return;
            case AppInfo.TYPE_SWITCH_OFF:
                showExitOrEraseDialog();
                return;
            default:
                try {
                    Intent i = new Intent(Intent.ACTION_MAIN);
                    i.addCategory(Intent.CATEGORY_LAUNCHER);
                    i.setComponent(new ComponentName(app.packageName, app.activityName));
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Exception e) {
                    Toast.makeText(this, "Could not open " + app.label, Toast.LENGTH_SHORT).show();
                }
        }
    }

    private void buildDots(int count) {
        dotsRow.removeAllViews();
        for (int i = 0; i < count; i++) {
            View dot = new View(this);
            dot.setBackground(ThemeEngine.pill(this, i == 0 ? Color.WHITE : 0x55FFFFFF, 0));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    UiHelpers.dp(this, i == count - 1 ? 8 : 6.5f),
                    UiHelpers.dp(this, 6.5f));
            lp.leftMargin = UiHelpers.dp(this, 4);
            lp.rightMargin = UiHelpers.dp(this, 4);
            dotsRow.addView(dot, lp);
        }
    }

    private void updateDots(int current) {
        for (int i = 0; i < dotsRow.getChildCount(); i++) {
            View dot = dotsRow.getChildAt(i);
            dot.setBackground(ThemeEngine.pill(this, i == current ? Color.WHITE : 0x55FFFFFF, 0));
        }
    }

    private void showExitOrEraseDialog() {
        String[] choices = {
                "Turn OFF (Open Control Hub)",
                "Erase Apple UI & Return to Android",
                "Cancel"
        };
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Switch OFF iPhone 18 Pro Max UI")
                .setItems(choices, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            AppPrefs.setUiEnabled(LauncherActivity.this, false);
                            try { stopService(new Intent(LauncherActivity.this, DynamicIslandService.class)); } catch (Exception ignored) {}
                            startActivity(new Intent(LauncherActivity.this, MainActivity.class));
                            finish();
                        } else if (which == 1) {
                            UiHelpers.switchOffAndErase(LauncherActivity.this);
                            Toast.makeText(LauncherActivity.this,
                                    "Apple UI erased safely. All your apps & data are untouched.",
                                    Toast.LENGTH_LONG).show();
                            UiHelpers.exitToAndroidHome(LauncherActivity.this);
                            finish();
                        }
                    }
                })
                .show();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        // Vertical swipe-down gesture for Control Center (right half) & Spotlight (left/center)
        if (lockScreen.getVisibility() != View.VISIBLE
                && controlCenter.getVisibility() != View.VISIBLE
                && spotlight.getVisibility() != View.VISIBLE) {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    gestureDownX = ev.getX();
                    gestureDownY = ev.getY();
                    gestureTriggered = false;
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (!gestureTriggered) {
                        float dy = ev.getY() - gestureDownY;
                        float dx = Math.abs(ev.getX() - gestureDownX);
                        if (dy > UiHelpers.dp(this, 68) && dy > dx * 1.6f) {
                            gestureTriggered = true;
                            if (gestureDownY < UiHelpers.dp(this, 120) && gestureDownX > root.getWidth() * 0.58f) {
                                controlCenter.show();
                                return true;
                            } else if (gestureDownY < root.getHeight() * 0.55f && pager.getCurrentPage() != pager.getPageCount() - 1) {
                                spotlight.show();
                                return true;
                            }
                        }
                    }
                    break;
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override
    public void onBackPressed() {
        if (controlCenter.getVisibility() == View.VISIBLE) {
            controlCenter.hide();
        } else if (spotlight.getVisibility() == View.VISIBLE) {
            spotlight.hide();
        } else if (dynamicIsland.isExpanded()) {
            dynamicIsland.collapse();
        } else if (pager.getCurrentPage() != 0) {
            pager.snapToPage(0);
        } else {
            // Friendly way back to Switch Hub when user presses Back from home
            startActivity(new Intent(this, MainActivity.class));
        }
    }
}
