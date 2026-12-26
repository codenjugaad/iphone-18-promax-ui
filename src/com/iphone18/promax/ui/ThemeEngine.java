package com.iphone18.promax.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;

public final class ThemeEngine {
    public static final String[] WALLPAPER_NAMES = {
            "Desert Titanium",
            "Cosmic Sapphire",
            "Natural Aurora",
            "Rose Graphite",
            "Obsidian Pro"
    };

    private static Bitmap cachedWallpaper;
    private static int cachedWallpaperIdx = -1;

    private ThemeEngine() {}

    public static void clearCache() {
        if (cachedWallpaper != null && !cachedWallpaper.isRecycled()) {
            cachedWallpaper.recycle();
        }
        cachedWallpaper = null;
        cachedWallpaperIdx = -1;
    }

    public static Bitmap getWallpaperBitmap(int index, int width, int height) {
        int safeIdx = Math.abs(index) % WALLPAPER_NAMES.length;
        if (cachedWallpaper != null && !cachedWallpaper.isRecycled()
                && cachedWallpaperIdx == safeIdx
                && cachedWallpaper.getWidth() == width
                && cachedWallpaper.getHeight() == height) {
            return cachedWallpaper;
        }
        // Render at crisp half-resolution for ultra-fast memory-friendly rendering
        int w = Math.max(360, Math.min(720, width));
        int h = Math.max(640, Math.min(1280, height));
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        drawWallpaper(c, w, h, safeIdx);
        cachedWallpaper = bmp;
        cachedWallpaperIdx = safeIdx;
        return bmp;
    }

    public static void drawWallpaper(Canvas c, int w, int h, int index) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        int bgTop, bgBot, orb1, orb2, orb3;
        switch (Math.abs(index) % WALLPAPER_NAMES.length) {
            case 1: // Cosmic Sapphire
                bgTop = 0xFF040714;
                bgBot = 0xFF0B112B;
                orb1 = 0xFF1D63FF;
                orb2 = 0xFF7B2FFF;
                orb3 = 0xFF00D4FF;
                break;
            case 2: // Natural Aurora
                bgTop = 0xFF050B0E;
                bgBot = 0xFF0C181C;
                orb1 = 0xFF2DD4BF;
                orb2 = 0xFF60A5FA;
                orb3 = 0xFFE2E8F0;
                break;
            case 3: // Rose Graphite
                bgTop = 0xFF0F060A;
                bgBot = 0xFF1C0C14;
                orb1 = 0xFFE11D48;
                orb2 = 0xFFF59E0B;
                orb3 = 0xFFC084FC;
                break;
            case 4: // Obsidian Pro
                bgTop = 0xFF020203;
                bgBot = 0xFF0A0A0E;
                orb1 = 0xFF94A3B8;
                orb2 = 0xFF334155;
                orb3 = 0xFF0A84FF;
                break;
            default: // Desert Titanium (Hero iPhone 18 Pro Max look!)
                bgTop = 0xFF0D0806;
                bgBot = 0xFF1A100A;
                orb1 = 0xFFE6A566;
                orb2 = 0xFF9A5B2F;
                orb3 = 0xFF3E6BFF;
                break;
        }

        // Base deep gradient
        p.setShader(new LinearGradient(0, 0, w, h, bgTop, bgBot, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);

        // Soft glowing liquid-titanium orbs
        p.setShader(new RadialGradient(w * 0.22f, h * 0.25f, w * 0.85f,
                withAlpha(orb1, 0xCC), withAlpha(orb1, 0x00), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);

        p.setShader(new RadialGradient(w * 0.85f, h * 0.48f, w * 0.90f,
                withAlpha(orb2, 0xBB), withAlpha(orb2, 0x00), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);

        p.setShader(new RadialGradient(w * 0.35f, h * 0.82f, w * 0.92f,
                withAlpha(orb3, 0x66), withAlpha(orb3, 0x00), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);

        // Sweeping flagship glass ribbon arcs
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.16f);
        p.setColor(withAlpha(0xFFFFFFFF, 0x0D));
        c.drawCircle(w * 0.50f, h * 0.46f, w * 0.62f, p);

        p.setStrokeWidth(w * 0.012f);
        p.setColor(withAlpha(orb1, 0x55));
        c.drawCircle(w * 0.50f, h * 0.46f, w * 0.53f, p);

        p.setStrokeWidth(w * 0.006f);
        p.setColor(withAlpha(0xFFFFFFFF, 0x26));
        c.drawCircle(w * 0.50f, h * 0.46f, w * 0.72f, p);

        // Subtle dark vignette at bottom for legible dock & labels
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, h * 0.68f, 0, h,
                0x00000000, 0x66000000, Shader.TileMode.CLAMP));
        c.drawRect(0, h * 0.68f, w, h, p);
    }

    public static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    public static GradientDrawable glassCard(Context ctx, float radiusDp, boolean dark, boolean ultra) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(UiHelpers.dpf(ctx, radiusDp));
        if (dark) {
            d.setColor(ultra ? 0x6E1C1C22 : 0xB81C1C22);
            d.setStroke(Math.max(1, UiHelpers.dp(ctx, 0.8f)), 0x33FFFFFF);
        } else {
            d.setColor(ultra ? 0x66FFFFFF : 0xB8F5F5F7);
            d.setStroke(Math.max(1, UiHelpers.dp(ctx, 0.8f)), 0x55FFFFFF);
        }
        return d;
    }

    public static GradientDrawable solidCard(Context ctx, int color, float radiusDp, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(UiHelpers.dpf(ctx, radiusDp));
        d.setColor(color);
        if (strokeColor != 0) {
            d.setStroke(Math.max(1, UiHelpers.dp(ctx, 0.8f)), strokeColor);
        }
        return d;
    }

    public static GradientDrawable pill(Context ctx, int color, int strokeColor) {
        return solidCard(ctx, color, 999f, strokeColor);
    }

    public static Bitmap createIosPhoneIcon(int size) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Path clip = UiHelpers.createSquirclePath(size, size, size * 0.235f);
        c.clipPath(clip);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, size, 0xFF5CE172, 0xFF22B14C, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, size, size, p);
        p.setShader(null);
        p.setColor(Color.WHITE);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(size * 0.13f);
        p.setStrokeCap(Paint.Cap.ROUND);
        c.drawArc(new RectF(size * 0.26f, size * 0.20f, size * 0.78f, size * 0.76f), 115, 118, false, p);
        return b;
    }

    public static Bitmap createIosMessagesIcon(int size) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.clipPath(UiHelpers.createSquirclePath(size, size, size * 0.235f));
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, size, 0xFF63EA78, 0xFF24B94F, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, size, size, p);
        p.setShader(null);
        p.setColor(Color.WHITE);
        c.drawOval(new RectF(size * 0.20f, size * 0.23f, size * 0.80f, size * 0.71f), p);
        Path tail = new Path();
        tail.moveTo(size * 0.34f, size * 0.65f);
        tail.lineTo(size * 0.24f, size * 0.80f);
        tail.lineTo(size * 0.46f, size * 0.68f);
        tail.close();
        c.drawPath(tail, p);
        return b;
    }

    public static Bitmap createIosSafariIcon(int size) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.clipPath(UiHelpers.createSquirclePath(size, size, size * 0.235f));
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        c.drawRect(0, 0, size, size, p);
        p.setShader(new LinearGradient(0, size * 0.1f, 0, size * 0.9f, 0xFF2AC7FF, 0xFF0A66FF, Shader.TileMode.CLAMP));
        c.drawCircle(size * 0.5f, size * 0.5f, size * 0.39f, p);
        p.setShader(null);
        // Red/White compass needle
        c.save();
        c.rotate(40, size * 0.5f, size * 0.5f);
        Path red = new Path();
        red.moveTo(size * 0.5f, size * 0.17f);
        red.lineTo(size * 0.42f, size * 0.50f);
        red.lineTo(size * 0.58f, size * 0.50f);
        red.close();
        p.setColor(0xFFFF3B30);
        c.drawPath(red, p);
        Path white = new Path();
        white.moveTo(size * 0.5f, size * 0.83f);
        white.lineTo(size * 0.42f, size * 0.50f);
        white.lineTo(size * 0.58f, size * 0.50f);
        white.close();
        p.setColor(Color.WHITE);
        c.drawPath(white, p);
        c.restore();
        return b;
    }

    public static Bitmap createIosCameraIcon(int size) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.clipPath(UiHelpers.createSquirclePath(size, size, size * 0.235f));
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, size, 0xFFECEEF2, 0xFF9EA4B0, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, size, size, p);
        p.setShader(null);
        p.setColor(0xFF23252A);
        c.drawRoundRect(new RectF(size * 0.16f, size * 0.30f, size * 0.84f, size * 0.76f), size * 0.08f, size * 0.08f, p);
        c.drawRoundRect(new RectF(size * 0.36f, size * 0.21f, size * 0.64f, size * 0.34f), size * 0.05f, size * 0.05f, p);
        p.setColor(0xFF5C626E);
        c.drawCircle(size * 0.5f, size * 0.53f, size * 0.16f, p);
        p.setColor(0xFF0A0A0D);
        c.drawCircle(size * 0.5f, size * 0.53f, size * 0.11f, p);
        p.setColor(0xFF38BDF8);
        c.drawCircle(size * 0.47f, size * 0.50f, size * 0.035f, p);
        return b;
    }

    public static Bitmap createIosCalculatorIcon(int size) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.clipPath(UiHelpers.createSquirclePath(size, size, size * 0.235f));
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFF1C1C1E);
        c.drawRect(0, 0, size, size, p);
        // Orange "=" pill
        p.setColor(0xFFFF9F0A);
        c.drawRoundRect(new RectF(size * 0.53f, size * 0.53f, size * 0.84f, size * 0.84f), size * 0.14f, size * 0.14f, p);
        // Three gray mini tiles
        p.setColor(0xFF505054);
        c.drawRoundRect(new RectF(size * 0.16f, size * 0.16f, size * 0.47f, size * 0.47f), size * 0.14f, size * 0.14f, p);
        c.drawRoundRect(new RectF(size * 0.53f, size * 0.16f, size * 0.84f, size * 0.47f), size * 0.14f, size * 0.14f, p);
        c.drawRoundRect(new RectF(size * 0.16f, size * 0.53f, size * 0.47f, size * 0.84f), size * 0.14f, size * 0.14f, p);
        p.setColor(Color.WHITE);
        p.setStrokeWidth(size * 0.055f);
        p.setStrokeCap(Paint.Cap.ROUND);
        // +
        c.drawLine(size * 0.315f, size * 0.24f, size * 0.315f, size * 0.39f, p);
        c.drawLine(size * 0.24f, size * 0.315f, size * 0.39f, size * 0.315f, p);
        // -
        c.drawLine(size * 0.61f, size * 0.315f, size * 0.76f, size * 0.315f, p);
        // x
        c.drawLine(size * 0.26f, size * 0.63f, size * 0.37f, size * 0.74f, p);
        c.drawLine(size * 0.37f, size * 0.63f, size * 0.26f, size * 0.74f, p);
        // =
        c.drawLine(size * 0.61f, size * 0.645f, size * 0.76f, size * 0.645f, p);
        c.drawLine(size * 0.61f, size * 0.725f, size * 0.76f, size * 0.725f, p);
        return b;
    }

    public static Bitmap createIosClockIcon(int size) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.clipPath(UiHelpers.createSquirclePath(size, size, size * 0.235f));
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFF0A0A0D);
        c.drawRect(0, 0, size, size, p);
        p.setColor(Color.WHITE);
        c.drawCircle(size * 0.5f, size * 0.5f, size * 0.39f, p);
        p.setColor(0xFF1C1C1E);
        p.setStrokeWidth(size * 0.045f);
        p.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(size * 0.5f, size * 0.5f, size * 0.5f, size * 0.24f, p);
        c.drawLine(size * 0.5f, size * 0.5f, size * 0.70f, size * 0.5f, p);
        p.setColor(0xFFFF9F0A);
        p.setStrokeWidth(size * 0.025f);
        c.drawLine(size * 0.5f, size * 0.5f, size * 0.36f, size * 0.70f, p);
        c.drawCircle(size * 0.5f, size * 0.5f, size * 0.04f, p);
        return b;
    }

    public static Bitmap createIosSettingsIcon(int size) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.clipPath(UiHelpers.createSquirclePath(size, size, size * 0.235f));
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, size, 0xFFAEAEB2, 0xFF636366, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, size, size, p);
        p.setShader(null);
        p.setColor(0xFF2C2C2E);
        c.drawCircle(size * 0.5f, size * 0.5f, size * 0.34f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(size * 0.085f);
        p.setColor(0xFFE5E5EA);
        c.drawCircle(size * 0.5f, size * 0.5f, size * 0.22f, p);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 8; i++) {
            c.save();
            c.rotate(i * 45, size * 0.5f, size * 0.5f);
            c.drawRoundRect(new RectF(size * 0.455f, size * 0.14f, size * 0.545f, size * 0.26f),
                    size * 0.02f, size * 0.02f, p);
            c.restore();
        }
        return b;
    }

    public static Bitmap createSwitchOffIcon(int size) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.clipPath(UiHelpers.createSquirclePath(size, size, size * 0.235f));
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, size, 0xFFFF5A52, 0xFFC92A2A, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, size, size, p);
        p.setShader(null);
        p.setColor(Color.WHITE);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(size * 0.085f);
        p.setStrokeCap(Paint.Cap.ROUND);
        c.drawArc(new RectF(size * 0.27f, size * 0.29f, size * 0.73f, size * 0.75f), -50, 280, false, p);
        c.drawLine(size * 0.5f, size * 0.20f, size * 0.5f, size * 0.49f, p);
        return b;
    }
}
