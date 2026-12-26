package com.iphone18.promax.ui;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Authentic iOS Clock app with Live Clock, Stopwatch (with laps), and Countdown Timer. */
public class ClockActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView bigClock;
    private TextView dateSub;
    private TextView swDisplay;
    private TextView swStartBtn;
    private TextView swLapsView;
    private TextView timerDisplay;
    private TextView timerStartBtn;

    private boolean swRunning = false;
    private long swElapsedMs = 0;
    private long swLastTick = 0;
    private int lapCount = 0;

    private boolean timerRunning = false;
    private long timerLeftMs = 5 * 60 * 1000L;
    private long timerLastTick = 0;

    private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
    private final SimpleDateFormat dateFmt = new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault());

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            Date now = new Date();
            bigClock.setText(timeFmt.format(now));
            dateSub.setText(dateFmt.format(now));

            long t = System.currentTimeMillis();
            if (swRunning) {
                swElapsedMs += (t - swLastTick);
                swLastTick = t;
                swDisplay.setText(formatSw(swElapsedMs));
            }
            if (timerRunning) {
                timerLeftMs -= (t - timerLastTick);
                timerLastTick = t;
                if (timerLeftMs <= 0) {
                    timerLeftMs = 0;
                    timerRunning = false;
                    timerStartBtn.setText("Start");
                    UiHelpers.hapticSoft(ClockActivity.this);
                }
                timerDisplay.setText(formatTimer(timerLeftMs));
            }
            handler.postDelayed(this, 60);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(UiHelpers.dp(this, 20), UiHelpers.dp(this, 48),
                UiHelpers.dp(this, 20), UiHelpers.dp(this, 24));

        TextView back = new TextView(this);
        back.setText("‹  Home");
        back.setTextColor(0xFFFF9F0A);
        back.setTextSize(16f);
        back.setTypeface(UiHelpers.iosFontMedium());
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        root.addView(back);

        // Live Clock Card
        LinearLayout clockCard = makeCard();
        TextView cTitle = makeSectionTitle("WORLD CLOCK · LOCAL");
        clockCard.addView(cTitle);
        bigClock = new TextView(this);
        bigClock.setTextColor(Color.WHITE);
        bigClock.setTextSize(46f);
        bigClock.setTypeface(UiHelpers.iosFontLight());
        clockCard.addView(bigClock);
        dateSub = new TextView(this);
        dateSub.setTextColor(0xFF98989F);
        dateSub.setTextSize(13.5f);
        clockCard.addView(dateSub);
        root.addView(clockCard, cardLp(16));

        // Stopwatch Card
        LinearLayout swCard = makeCard();
        swCard.addView(makeSectionTitle("STOPWATCH"));
        swDisplay = new TextView(this);
        swDisplay.setText("00:00.00");
        swDisplay.setTextColor(Color.WHITE);
        swDisplay.setTextSize(42f);
        swDisplay.setTypeface(UiHelpers.iosFontLight());
        swCard.addView(swDisplay);

        LinearLayout swBtns = new LinearLayout(this);
        swBtns.setOrientation(LinearLayout.HORIZONTAL);
        swStartBtn = makePillBtn("Start", 0xFF1D4D2B, 0xFF34C759);
        swStartBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                swRunning = !swRunning;
                swLastTick = System.currentTimeMillis();
                swStartBtn.setText(swRunning ? "Stop" : "Start");
                swStartBtn.setBackground(ThemeEngine.pill(ClockActivity.this,
                        swRunning ? 0xFF4F1D1B : 0xFF1D4D2B, 0));
                swStartBtn.setTextColor(swRunning ? 0xFFFF453A : 0xFF34C759);
            }
        });
        TextView lapBtn = makePillBtn("Lap / Reset", 0xFF2C2C2E, Color.WHITE);
        lapBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                if (swRunning) {
                    lapCount++;
                    String prev = swLapsView.getText().toString();
                    swLapsView.setText("Lap " + lapCount + "  ·  " + formatSw(swElapsedMs)
                            + (prev.isEmpty() ? "" : "\n" + prev));
                } else {
                    swElapsedMs = 0;
                    lapCount = 0;
                    swDisplay.setText("00:00.00");
                    swLapsView.setText("");
                }
            }
        });
        swBtns.addView(swStartBtn, btnLp(0));
        swBtns.addView(lapBtn, btnLp(UiHelpers.dp(this, 10)));
        swCard.addView(swBtns, cardLp(10));

        swLapsView = new TextView(this);
        swLapsView.setTextColor(0xFFD1D1D6);
        swLapsView.setTextSize(13f);
        swLapsView.setMaxLines(3);
        swCard.addView(swLapsView, cardLp(8));
        root.addView(swCard, cardLp(14));

        // Timer Card
        LinearLayout tCard = makeCard();
        tCard.addView(makeSectionTitle("TIMER"));
        timerDisplay = new TextView(this);
        timerDisplay.setText(formatTimer(timerLeftMs));
        timerDisplay.setTextColor(0xFFFF9F0A);
        timerDisplay.setTextSize(42f);
        timerDisplay.setTypeface(UiHelpers.iosFontLight());
        tCard.addView(timerDisplay);

        LinearLayout presets = new LinearLayout(this);
        presets.setOrientation(LinearLayout.HORIZONTAL);
        int[] mins = {1, 5, 10, 30};
        for (final int m : mins) {
            TextView p = makePillBtn(m + "m", 0xFF2C2C2E, Color.WHITE);
            p.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    UiHelpers.hapticTap(v);
                    timerRunning = false;
                    timerLeftMs = m * 60 * 1000L;
                    timerDisplay.setText(formatTimer(timerLeftMs));
                    timerStartBtn.setText("Start");
                }
            });
            presets.addView(p, btnLp(m == 1 ? 0 : UiHelpers.dp(this, 6)));
        }
        tCard.addView(presets, cardLp(10));

        timerStartBtn = makePillBtn("Start", 0xFF4F3410, 0xFFFF9F0A);
        timerStartBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                if (timerLeftMs <= 0) timerLeftMs = 60 * 1000L;
                timerRunning = !timerRunning;
                timerLastTick = System.currentTimeMillis();
                timerStartBtn.setText(timerRunning ? "Pause" : "Start");
            }
        });
        tCard.addView(timerStartBtn, cardLp(10));
        root.addView(tCard, cardLp(14));

        setContentView(root);
        UiHelpers.enableEdgeToEdge(this, true);
    }

    private LinearLayout makeCard() {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(UiHelpers.dp(this, 18), UiHelpers.dp(this, 16),
                UiHelpers.dp(this, 18), UiHelpers.dp(this, 16));
        ll.setBackground(ThemeEngine.solidCard(this, 0xFF1C1C1E, 24f, 0x22FFFFFF));
        return ll;
    }

    private TextView makeSectionTitle(String t) {
        TextView tv = new TextView(this);
        tv.setText(t);
        tv.setTextColor(0xFF98989F);
        tv.setTextSize(11.5f);
        tv.setTypeface(UiHelpers.iosFont(true));
        tv.setLetterSpacing(0.1f);
        return tv;
    }

    private TextView makePillBtn(String t, int bg, int fg) {
        TextView tv = new TextView(this);
        tv.setText(t);
        tv.setTextColor(fg);
        tv.setTextSize(14f);
        tv.setTypeface(UiHelpers.iosFont(true));
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(UiHelpers.dp(this, 12), UiHelpers.dp(this, 10),
                UiHelpers.dp(this, 12), UiHelpers.dp(this, 10));
        tv.setBackground(ThemeEngine.pill(this, bg, 0));
        return tv;
    }

    private LinearLayout.LayoutParams cardLp(int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = UiHelpers.dp(this, topDp);
        return lp;
    }

    private LinearLayout.LayoutParams btnLp(int leftPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = leftPx;
        return lp;
    }

    private String formatSw(long ms) {
        long min = ms / 60000;
        long sec = (ms / 1000) % 60;
        long cs = (ms / 10) % 100;
        return String.format(Locale.US, "%02d:%02d.%02d", min, sec, cs);
    }

    private String formatTimer(long ms) {
        long total = Math.max(0, (ms + 999) / 1000);
        long min = total / 60;
        long sec = total % 60;
        return String.format(Locale.US, "%02d:%02d", min, sec);
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(ticker);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(ticker);
        super.onPause();
    }
}
