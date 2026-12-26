package com.iphone18.promax.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Crisp iOS-style status bar with live clock, signal bars, Wi-Fi arcs, and live battery capsule. */
public final class StatusBarView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SimpleDateFormat fmt = new SimpleDateFormat("h:mm", Locale.getDefault());
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean showClock = true;
    private int batteryPct = 100;
    private boolean charging = false;
    private boolean wifiOn = true;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            refreshStatus();
            handler.postDelayed(this, 10000);
        }
    };

    public StatusBarView(Context context) {
        super(context);
        refreshStatus();
    }

    public void setShowClock(boolean show) {
        this.showClock = show;
        invalidate();
    }

    public void refreshStatus() {
        batteryPct = UiHelpers.getBatteryPercent(getContext());
        charging = UiHelpers.isCharging(getContext());
        wifiOn = UiHelpers.isWifiConnected(getContext());
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        handler.post(ticker);
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacks(ticker);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;

        float cy = h * 0.52f;
        float pad = UiHelpers.dpf(getContext(), 22f);

        // Left: Crisp iOS Time
        if (showClock) {
            paint.setColor(Color.WHITE);
            paint.setTypeface(UiHelpers.iosFont(true));
            paint.setTextSize(UiHelpers.dpf(getContext(), 15.5f));
            paint.setTextAlign(Paint.Align.LEFT);
            Paint.FontMetrics fm = paint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(fmt.format(new Date()), pad, textY, paint);
        }

        // Right cluster: Battery Capsule -> Wi-Fi -> Signal Bars
        float right = w - pad;

        // Battery capsule
        float batW = UiHelpers.dpf(getContext(), 25f);
        float batH = UiHelpers.dpf(getContext(), 12.5f);
        float batX = right - batW - UiHelpers.dpf(getContext(), 2f);
        float batY = cy - batH * 0.5f;

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(UiHelpers.dpf(getContext(), 1.2f));
        paint.setColor(0x99FFFFFF);
        canvas.drawRoundRect(new RectF(batX, batY, batX + batW, batY + batH),
                UiHelpers.dpf(getContext(), 3.6f), UiHelpers.dpf(getContext(), 3.6f), paint);

        // Battery nub
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x99FFFFFF);
        canvas.drawRoundRect(new RectF(batX + batW + UiHelpers.dpf(getContext(), 1.2f),
                cy - UiHelpers.dpf(getContext(), 2.2f),
                batX + batW + UiHelpers.dpf(getContext(), 3.0f),
                cy + UiHelpers.dpf(getContext(), 2.2f)), 2, 2, paint);

        // Fill level
        float inset = UiHelpers.dpf(getContext(), 2.0f);
        float fillMax = batW - inset * 2;
        float fillW = Math.max(UiHelpers.dpf(getContext(), 2f), fillMax * (batteryPct / 100f));
        int fillColor = charging ? 0xFF34C759 : (batteryPct <= 20 ? 0xFFFF453A : Color.WHITE);
        paint.setColor(fillColor);
        canvas.drawRoundRect(new RectF(batX + inset, batY + inset, batX + inset + fillW, batY + batH - inset),
                UiHelpers.dpf(getContext(), 2f), UiHelpers.dpf(getContext(), 2f), paint);

        // Battery percentage text inside/next to capsule
        paint.setTextAlign(Paint.Align.RIGHT);
        paint.setTypeface(UiHelpers.iosFont(true));
        paint.setTextSize(UiHelpers.dpf(getContext(), 10.5f));
        paint.setColor(0xE8FFFFFF);
        Paint.FontMetrics bfm = paint.getFontMetrics();
        canvas.drawText(batteryPct + "%", batX - UiHelpers.dpf(getContext(), 5f),
                cy - (bfm.ascent + bfm.descent) * 0.5f, paint);

        // Wi-Fi arcs
        float wifiCx = batX - UiHelpers.dpf(getContext(), 42f);
        float wifiCy = cy + UiHelpers.dpf(getContext(), 4.5f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(UiHelpers.dpf(getContext(), 1.7f));
        paint.setColor(wifiOn ? Color.WHITE : 0x55FFFFFF);
        for (int i = 1; i <= 3; i++) {
            float rad = UiHelpers.dpf(getContext(), 3.2f * i);
            canvas.drawArc(new RectF(wifiCx - rad, wifiCy - rad, wifiCx + rad, wifiCy + rad),
                    225, 90, false, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(wifiCx, wifiCy - UiHelpers.dpf(getContext(), 0.5f), UiHelpers.dpf(getContext(), 1.2f), paint);

        // 4 Cellular signal bars
        float sigStart = wifiCx - UiHelpers.dpf(getContext(), 25f);
        float barW = UiHelpers.dpf(getContext(), 2.8f);
        float gap = UiHelpers.dpf(getContext(), 2.1f);
        paint.setColor(Color.WHITE);
        for (int i = 0; i < 4; i++) {
            float bh = UiHelpers.dpf(getContext(), 4.2f + i * 2.2f);
            float bx = sigStart + i * (barW + gap);
            canvas.drawRoundRect(new RectF(bx, cy + UiHelpers.dpf(getContext(), 5f) - bh,
                    bx + barW, cy + UiHelpers.dpf(getContext(), 5f)), 2, 2, paint);
        }
    }
}
