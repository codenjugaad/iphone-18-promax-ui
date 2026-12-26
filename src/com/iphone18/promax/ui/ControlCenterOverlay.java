package com.iphone18.promax.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioManager;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * Authentic iPhone 18 Pro Max Liquid Glass Control Center.
 * Real Flashlight, real Volume, real Window Brightness, real Media Keys,
 * Wallpaper cycle, Calculator/Clock/Camera launch, Lock Screen, and Red Power OFF button.
 */
public final class ControlCenterOverlay extends FrameLayout {
    public interface Listener {
        void onExitUiRequested();
        void onWallpaperCycled();
        void onLockRequested();
        void onTorchToggled(boolean on);
    }

    private final LinearLayout panel;
    private final TextView torchTile;
    private final TextView glassTile;
    private final SeekBar volumeBar;
    private final SeekBar brightnessBar;
    private final AudioManager audioManager;
    private Listener listener;
    private final Activity hostActivity;

    public ControlCenterOverlay(Activity activity) {
        super(activity);
        this.hostActivity = activity;
        this.audioManager = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);

        setBackgroundColor(0xB8000000);
        setVisibility(GONE);
        setClickable(true);
        setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                hide();
            }
        });

        panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(UiHelpers.dp(activity, 20), UiHelpers.dp(activity, 56),
                UiHelpers.dp(activity, 20), UiHelpers.dp(activity, 28));
        panel.setClickable(true);

        // Header bar with Power OFF pill on top right (signature iOS 18+ Control Center!)
        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(activity);
        title.setText("Control Center");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20f);
        title.setTypeface(UiHelpers.iosFont(true));
        topRow.addView(title, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        TextView powerBtn = new TextView(activity);
        powerBtn.setText("⏻  OFF UI");
        powerBtn.setTextColor(Color.WHITE);
        powerBtn.setTextSize(12.5f);
        powerBtn.setTypeface(UiHelpers.iosFont(true));
        powerBtn.setPadding(UiHelpers.dp(activity, 14), UiHelpers.dp(activity, 8),
                UiHelpers.dp(activity, 14), UiHelpers.dp(activity, 8));
        powerBtn.setBackground(ThemeEngine.pill(activity, 0xCCFF453A, 0x44FFFFFF));
        powerBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                hide();
                if (listener != null) listener.onExitUiRequested();
            }
        });
        topRow.addView(powerBtn);
        panel.addView(topRow);

        // Row 1: Connectivity 2x2 module + Now Playing module
        LinearLayout row1 = new LinearLayout(activity);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r1lp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, UiHelpers.dp(activity, 134));
        r1lp.topMargin = UiHelpers.dp(activity, 18);

        // Connectivity 2x2 bento
        GridLayout conn = new GridLayout(activity);
        conn.setColumnCount(2);
        conn.setRowCount(2);
        conn.setPadding(UiHelpers.dp(activity, 10), UiHelpers.dp(activity, 10),
                UiHelpers.dp(activity, 10), UiHelpers.dp(activity, 10));
        conn.setBackground(ThemeEngine.glassCard(activity, 24f, true, true));

        conn.addView(makeConnCircle(activity, "✈", 0xFFFF9F0A, Settings.ACTION_AIRPLANE_MODE_SETTINGS), gridCellLp());
        conn.addView(makeConnCircle(activity, "📶", 0xFF0A84FF, Settings.ACTION_WIFI_SETTINGS), gridCellLp());
        conn.addView(makeConnCircle(activity, "ᛒ", 0xFF0A84FF, Settings.ACTION_BLUETOOTH_SETTINGS), gridCellLp());
        conn.addView(makeConnCircle(activity, "⇅", 0xFF34C759, Settings.ACTION_WIRELESS_SETTINGS), gridCellLp());

        LinearLayout.LayoutParams connLp = new LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1f);
        connLp.rightMargin = UiHelpers.dp(activity, 10);
        row1.addView(conn, connLp);

        // Now Playing module
        LinearLayout media = new LinearLayout(activity);
        media.setOrientation(LinearLayout.VERTICAL);
        media.setGravity(Gravity.CENTER);
        media.setPadding(UiHelpers.dp(activity, 14), UiHelpers.dp(activity, 14),
                UiHelpers.dp(activity, 14), UiHelpers.dp(activity, 14));
        media.setBackground(ThemeEngine.glassCard(activity, 24f, true, true));

        TextView mLabel = new TextView(activity);
        mLabel.setText("Now Playing");
        mLabel.setTextColor(0xFFFFFFFF);
        mLabel.setTextSize(14f);
        mLabel.setTypeface(UiHelpers.iosFont(true));
        media.addView(mLabel);

        TextView mSub = new TextView(activity);
        mSub.setText("Media Control");
        mSub.setTextColor(0xAAFFFFFF);
        mSub.setTextSize(11.5f);
        LinearLayout.LayoutParams mslp = new LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        mslp.topMargin = UiHelpers.dp(activity, 2);
        media.addView(mSub, mslp);

        LinearLayout mBtns = new LinearLayout(activity);
        mBtns.setOrientation(LinearLayout.HORIZONTAL);
        mBtns.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams mblp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        mblp.topMargin = UiHelpers.dp(activity, 16);

        mBtns.addView(makeMediaBtn(activity, "⏮", KeyEvent.KEYCODE_MEDIA_PREVIOUS));
        mBtns.addView(makeMediaBtn(activity, "⏯", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
        mBtns.addView(makeMediaBtn(activity, "⏭", KeyEvent.KEYCODE_MEDIA_NEXT));
        media.addView(mBtns, mblp);

        LinearLayout.LayoutParams mediaLp = new LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1f);
        row1.addView(media, mediaLp);
        panel.addView(row1, r1lp);

        // Row 2: Brightness & Volume smooth sliders card
        LinearLayout sliders = new LinearLayout(activity);
        sliders.setOrientation(LinearLayout.VERTICAL);
        sliders.setPadding(UiHelpers.dp(activity, 18), UiHelpers.dp(activity, 16),
                UiHelpers.dp(activity, 18), UiHelpers.dp(activity, 16));
        sliders.setBackground(ThemeEngine.glassCard(activity, 24f, true, true));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        slp.topMargin = UiHelpers.dp(activity, 12);

        TextView bTitle = new TextView(activity);
        bTitle.setText("☀  Display Brightness");
        bTitle.setTextColor(Color.WHITE);
        bTitle.setTextSize(13f);
        bTitle.setTypeface(UiHelpers.iosFontMedium());
        sliders.addView(bTitle);

        brightnessBar = new SeekBar(activity);
        brightnessBar.setMax(100);
        brightnessBar.setProgress(75);
        brightnessBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (!fromUser) return;
                WindowManager.LayoutParams lp = hostActivity.getWindow().getAttributes();
                lp.screenBrightness = Math.max(0.08f, progress / 100f);
                hostActivity.getWindow().setAttributes(lp);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        barLp.topMargin = UiHelpers.dp(activity, 6);
        sliders.addView(brightnessBar, barLp);

        TextView vTitle = new TextView(activity);
        vTitle.setText("🔊  Media Volume");
        vTitle.setTextColor(Color.WHITE);
        vTitle.setTextSize(13f);
        vTitle.setTypeface(UiHelpers.iosFontMedium());
        LinearLayout.LayoutParams vtlp = new LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        vtlp.topMargin = UiHelpers.dp(activity, 12);
        sliders.addView(vTitle, vtlp);

        volumeBar = new SeekBar(activity);
        int maxVol = audioManager != null ? audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC) : 15;
        int curVol = audioManager != null ? audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) : 8;
        volumeBar.setMax(Math.max(1, maxVol));
        volumeBar.setProgress(curVol);
        volumeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser && audioManager != null) {
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        sliders.addView(volumeBar, barLp);
        panel.addView(sliders, slp);

        // Row 3: Quick action bento tiles (4x2)
        GridLayout quick = new GridLayout(activity);
        quick.setColumnCount(4);
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        qlp.topMargin = UiHelpers.dp(activity, 12);

        torchTile = makeQuickTile(activity, "⚡\nFlash");
        torchTile.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                UiHelpers.bounceTap(v);
                boolean on = UiHelpers.toggleTorch(getContext());
                updateTorchTile(on);
                if (listener != null) listener.onTorchToggled(on);
            }
        });
        quick.addView(torchTile, tileLp(activity));

        TextView calcTile = makeQuickTile(activity, "±\nCalc");
        calcTile.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                hide();
                hostActivity.startActivity(new Intent(hostActivity, CalculatorActivity.class));
            }
        });
        quick.addView(calcTile, tileLp(activity));

        TextView timerTile = makeQuickTile(activity, "◷\nClock");
        timerTile.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                hide();
                hostActivity.startActivity(new Intent(hostActivity, ClockActivity.class));
            }
        });
        quick.addView(timerTile, tileLp(activity));

        TextView camTile = makeQuickTile(activity, "◉\nCamera");
        camTile.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                hide();
                UiHelpers.openCamera(getContext());
            }
        });
        quick.addView(camTile, tileLp(activity));

        TextView wallTile = makeQuickTile(activity, "◐\nTheme");
        wallTile.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                UiHelpers.bounceTap(v);
                int next = (AppPrefs.getWallpaperIndex(getContext()) + 1) % ThemeEngine.WALLPAPER_NAMES.length;
                AppPrefs.setWallpaperIndex(getContext(), next);
                if (listener != null) listener.onWallpaperCycled();
            }
        });
        quick.addView(wallTile, tileLp(activity));

        glassTile = makeQuickTile(activity, "◈\nGlass");
        glassTile.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                UiHelpers.bounceTap(v);
                boolean next = !AppPrefs.isUltraGlass(getContext());
                AppPrefs.setUltraGlass(getContext(), next);
                updateGlassTile(next);
            }
        });
        quick.addView(glassTile, tileLp(activity));

        TextView lockTile = makeQuickTile(activity, "🔒\nLock");
        lockTile.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                hide();
                if (listener != null) listener.onLockRequested();
            }
        });
        quick.addView(lockTile, tileLp(activity));

        TextView settingsTile = makeQuickTile(activity, "⚙\nSettings");
        settingsTile.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                hide();
                hostActivity.startActivity(new Intent(hostActivity, IosSettingsActivity.class));
            }
        });
        quick.addView(settingsTile, tileLp(activity));

        panel.addView(quick, qlp);

        TextView dismissHint = new TextView(activity);
        dismissHint.setText("Tap outside or swipe up to close");
        dismissHint.setTextColor(0x99FFFFFF);
        dismissHint.setTextSize(12f);
        dismissHint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dhlp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        dhlp.topMargin = UiHelpers.dp(activity, 20);
        panel.addView(dismissHint, dhlp);

        addView(panel, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.TOP));
        updateGlassTile(AppPrefs.isUltraGlass(activity));
    }

    private GridLayout.LayoutParams gridCellLp() {
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = 0;
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        lp.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        lp.setMargins(UiHelpers.dp(getContext(), 5), UiHelpers.dp(getContext(), 5),
                UiHelpers.dp(getContext(), 5), UiHelpers.dp(getContext(), 5));
        return lp;
    }

    private TextView makeConnCircle(Context ctx, String icon, int color, final String settingsAction) {
        TextView tv = new TextView(ctx);
        tv.setText(icon);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(18f);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(ThemeEngine.solidCard(ctx, color, 28f, 0x33FFFFFF));
        tv.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                UiHelpers.bounceTap(v);
                try {
                    Intent i = new Intent(settingsAction);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    getContext().startActivity(i);
                } catch (Exception ignored) {}
            }
        });
        return tv;
    }

    private TextView makeMediaBtn(Context ctx, String symbol, final int keyCode) {
        TextView tv = new TextView(ctx);
        tv.setText(symbol);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(20f);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(UiHelpers.dp(ctx, 10), UiHelpers.dp(ctx, 6),
                UiHelpers.dp(ctx, 10), UiHelpers.dp(ctx, 6));
        tv.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                UiHelpers.bounceTap(v);
                UiHelpers.dispatchMediaKey(getContext(), keyCode);
            }
        });
        return tv;
    }

    private GridLayout.LayoutParams tileLp(Context ctx) {
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = UiHelpers.dp(ctx, 76);
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        int m = UiHelpers.dp(ctx, 5);
        lp.setMargins(m, m, m, m);
        return lp;
    }

    private TextView makeQuickTile(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(12.5f);
        tv.setTypeface(UiHelpers.iosFontMedium());
        tv.setGravity(Gravity.CENTER);
        tv.setLineSpacing(UiHelpers.dpf(ctx, 4), 1f);
        tv.setBackground(ThemeEngine.glassCard(ctx, 20f, true, true));
        return tv;
    }

    public void updateTorchTile(boolean on) {
        torchTile.setBackground(on
                ? ThemeEngine.solidCard(getContext(), Color.WHITE, 20f, 0x33FFFFFF)
                : ThemeEngine.glassCard(getContext(), 20f, true, true));
        torchTile.setTextColor(on ? Color.BLACK : Color.WHITE);
    }

    private void updateGlassTile(boolean ultra) {
        glassTile.setText(ultra ? "◈\nUltra" : "◈\nFrost");
        glassTile.setBackground(ultra
                ? ThemeEngine.solidCard(getContext(), 0xCC0A84FF, 20f, 0x44FFFFFF)
                : ThemeEngine.glassCard(getContext(), 20f, true, false));
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void show() {
        if (audioManager != null) {
            volumeBar.setProgress(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC));
        }
        updateTorchTile(UiHelpers.isTorchOn());
        setVisibility(VISIBLE);
        setAlpha(0f);
        panel.setTranslationY(-UiHelpers.dp(getContext(), 60));
        animate().alpha(1f).setDuration(200).start();
        panel.animate().translationY(0f).setDuration(300)
                .setInterpolator(new OvershootInterpolator(1.1f)).start();
    }

    public void hide() {
        if (getVisibility() != VISIBLE) return;
        panel.animate().translationY(-UiHelpers.dp(getContext(), 60)).setDuration(180).start();
        animate().alpha(0f).setDuration(180).withEndAction(new Runnable() {
            @Override
            public void run() {
                setVisibility(GONE);
            }
        }).start();
    }
}
