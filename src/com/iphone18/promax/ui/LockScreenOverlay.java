package com.iphone18.promax.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * iPhone 18 Pro Max Lock Screen with massive depth clock, animated Face ID unlock,
 * frosted notification card, real Flashlight & Camera corner buttons, and swipe-up unlock.
 */
public final class LockScreenOverlay extends FrameLayout {
    public interface Listener {
        void onUnlocked();
    }

    private final TextView faceIdBadge;
    private final TextView dateView;
    private final TextView clockView;
    private final TextView torchBtn;
    private final TextView notifSub;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("h:mm", Locale.getDefault());
    private final SimpleDateFormat dateFmt = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault());
    private Listener listener;
    private float downY = 0f;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            updateClock();
            handler.postDelayed(this, 10000);
        }
    };

    public LockScreenOverlay(Context context) {
        super(context);
        setClickable(true);
        setFocusable(true);
        setBackgroundColor(0x66000000);

        LinearLayout center = new LinearLayout(context);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER_HORIZONTAL);
        center.setPadding(UiHelpers.dp(context, 24), UiHelpers.dp(context, 92),
                UiHelpers.dp(context, 24), UiHelpers.dp(context, 24));

        // Face ID pill indicator
        faceIdBadge = new TextView(context);
        faceIdBadge.setText("◎  Face ID");
        faceIdBadge.setTextColor(0xEEFFFFFF);
        faceIdBadge.setTextSize(12.5f);
        faceIdBadge.setTypeface(UiHelpers.iosFontMedium());
        faceIdBadge.setPadding(UiHelpers.dp(context, 14), UiHelpers.dp(context, 6),
                UiHelpers.dp(context, 14), UiHelpers.dp(context, 6));
        faceIdBadge.setBackground(ThemeEngine.pill(context, 0x441C1C22, 0x33FFFFFF));
        faceIdBadge.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerFaceIdUnlock();
            }
        });
        center.addView(faceIdBadge);

        dateView = new TextView(context);
        dateView.setTextColor(0xE0FFFFFF);
        dateView.setTextSize(19f);
        dateView.setTypeface(UiHelpers.iosFontMedium());
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        dlp.topMargin = UiHelpers.dp(context, 18);
        center.addView(dateView, dlp);

        clockView = new TextView(context);
        clockView.setTextColor(0xF6FFFFFF);
        clockView.setTextSize(84f);
        clockView.setTypeface(UiHelpers.iosFont(true));
        clockView.setIncludeFontPadding(false);
        clockView.setShadowLayer(24f, 0f, 6f, 0x55000000);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        clp.topMargin = UiHelpers.dp(context, -4);
        center.addView(clockView, clp);

        addView(center, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.TOP));

        // Subtle frosted welcome notification stack near bottom
        LinearLayout notifCard = new LinearLayout(context);
        notifCard.setOrientation(LinearLayout.VERTICAL);
        notifCard.setPadding(UiHelpers.dp(context, 16), UiHelpers.dp(context, 13),
                UiHelpers.dp(context, 16), UiHelpers.dp(context, 13));
        notifCard.setBackground(ThemeEngine.glassCard(context, 22f, true, true));

        LinearLayout nHead = new LinearLayout(context);
        nHead.setOrientation(LinearLayout.HORIZONTAL);
        TextView nTitle = new TextView(context);
        nTitle.setText("iPhone 18 Pro Max UI");
        nTitle.setTextColor(Color.WHITE);
        nTitle.setTextSize(13.5f);
        nTitle.setTypeface(UiHelpers.iosFont(true));
        nHead.addView(nTitle, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        TextView nTime = new TextView(context);
        nTime.setText("now");
        nTime.setTextColor(0xAAFFFFFF);
        nTime.setTextSize(12f);
        nHead.addView(nTime);
        notifCard.addView(nHead);

        notifSub = new TextView(context);
        notifSub.setText("All your apps & data are untouched. Swipe up or tap Face ID to unlock.");
        notifSub.setTextColor(0xD8FFFFFF);
        notifSub.setTextSize(12.5f);
        LinearLayout.LayoutParams nslp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        nslp.topMargin = UiHelpers.dp(context, 3);
        notifCard.addView(notifSub, nslp);

        LayoutParams nlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        nlp.leftMargin = UiHelpers.dp(context, 18);
        nlp.rightMargin = UiHelpers.dp(context, 18);
        nlp.bottomMargin = UiHelpers.dp(context, 126);
        addView(notifCard, nlp);

        // Bottom corner Flashlight & Camera glass circles
        torchBtn = makeCircleButton(context, "⚡");
        torchBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                UiHelpers.bounceTap(v);
                boolean on = UiHelpers.toggleTorch(getContext());
                updateTorchVisual(on);
            }
        });
        LayoutParams tlp = new LayoutParams(UiHelpers.dp(context, 54), UiHelpers.dp(context, 54), Gravity.BOTTOM | Gravity.START);
        tlp.leftMargin = UiHelpers.dp(context, 36);
        tlp.bottomMargin = UiHelpers.dp(context, 42);
        addView(torchBtn, tlp);

        TextView camBtn = makeCircleButton(context, "◉");
        camBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                UiHelpers.bounceTap(v);
                UiHelpers.openCamera(getContext());
            }
        });
        LayoutParams calp = new LayoutParams(UiHelpers.dp(context, 54), UiHelpers.dp(context, 54), Gravity.BOTTOM | Gravity.END);
        calp.rightMargin = UiHelpers.dp(context, 36);
        calp.bottomMargin = UiHelpers.dp(context, 42);
        addView(camBtn, calp);

        TextView hint = new TextView(context);
        hint.setText("Swipe up to open");
        hint.setTextColor(0xCCFFFFFF);
        hint.setTextSize(12.5f);
        hint.setTypeface(UiHelpers.iosFontMedium());
        LayoutParams hlp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        hlp.bottomMargin = UiHelpers.dp(context, 28);
        addView(hint, hlp);

        View homeBar = new View(context);
        homeBar.setBackground(ThemeEngine.pill(context, 0xCCFFFFFF, 0));
        LayoutParams hblp = new LayoutParams(UiHelpers.dp(context, 134), UiHelpers.dp(context, 5),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        hblp.bottomMargin = UiHelpers.dp(context, 10);
        addView(homeBar, hblp);

        updateClock();
    }

    private TextView makeCircleButton(Context ctx, String symbol) {
        TextView tv = new TextView(ctx);
        tv.setText(symbol);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(20f);
        tv.setGravity(Gravity.CENTER);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(0x661C1C22);
        d.setStroke(Math.max(1, UiHelpers.dp(ctx, 1)), 0x44FFFFFF);
        tv.setBackground(d);
        return tv;
    }

    private void updateTorchVisual(boolean on) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(on ? Color.WHITE : 0x661C1C22);
        d.setStroke(Math.max(1, UiHelpers.dp(getContext(), 1)), 0x44FFFFFF);
        torchBtn.setBackground(d);
        torchBtn.setTextColor(on ? Color.BLACK : Color.WHITE);
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void updateClock() {
        Date now = new Date();
        clockView.setText(timeFmt.format(now));
        dateView.setText(dateFmt.format(now));
        updateTorchVisual(UiHelpers.isTorchOn());
        int pct = UiHelpers.getBatteryPercent(getContext());
        boolean chg = UiHelpers.isCharging(getContext());
        notifSub.setText("Battery " + pct + "%" + (chg ? " (Charging)" : "")
                + " · Safe overlay mode · Swipe up to unlock.");
    }

    public void show() {
        updateClock();
        faceIdBadge.setText("◎  Face ID");
        faceIdBadge.setBackground(ThemeEngine.pill(getContext(), 0x441C1C22, 0x33FFFFFF));
        setVisibility(VISIBLE);
        setTranslationY(0f);
        setAlpha(1f);
        setScaleX(1f);
        setScaleY(1f);
    }

    private void triggerFaceIdUnlock() {
        UiHelpers.hapticSoft(getContext());
        faceIdBadge.setText("✓  Unlocked");
        faceIdBadge.setBackground(ThemeEngine.pill(getContext(), 0xCC34C759, 0x55FFFFFF));
        faceIdBadge.animate().scaleX(1.08f).scaleY(1.08f).setDuration(160)
                .setInterpolator(new OvershootInterpolator(2.2f)).withEndAction(new Runnable() {
            @Override
            public void run() {
                unlock();
            }
        }).start();
    }

    public void unlock() {
        animate().translationY(-getHeight() * 0.25f).alpha(0f).scaleX(1.04f).scaleY(1.04f)
                .setDuration(280).withEndAction(new Runnable() {
            @Override
            public void run() {
                setVisibility(GONE);
                setTranslationY(0f);
                setScaleX(1f);
                setScaleY(1f);
                if (listener != null) listener.onUnlocked();
            }
        }).start();
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downY = ev.getY();
                return true;
            case MotionEvent.ACTION_MOVE:
                float dy = ev.getY() - downY;
                if (dy < 0) {
                    setTranslationY(dy * 0.85f);
                    float prog = Math.min(1f, Math.abs(dy) / (getHeight() * 0.35f));
                    setAlpha(1f - prog * 0.7f);
                }
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                float delta = ev.getY() - downY;
                if (delta < -UiHelpers.dp(getContext(), 80)) {
                    unlock();
                } else {
                    animate().translationY(0f).alpha(1f).setDuration(220)
                            .setInterpolator(new OvershootInterpolator(1.2f)).start();
                }
                return true;
        }
        return super.onTouchEvent(ev);
    }
}
