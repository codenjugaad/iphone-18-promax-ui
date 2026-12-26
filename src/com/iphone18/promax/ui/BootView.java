package com.iphone18.promax.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;

/**
 * Hardware-accelerated "New iPhone Boot" sequence:
 *  Phase 1 (0.00 - 0.52): Glowing obsidian-white titanium fruit emblem + Apple-style rounded progress bar.
 *  Phase 2 (0.52 - 0.92): Smooth fade to radiant cursive "hello" calligraphy stroke + "iPhone 18 Pro Max".
 *  Phase 3 (0.92 - 1.00): Crossfade reveal into the live Lock/Home screen.
 */
public final class BootView extends View {
    public interface Listener {
        void onBootFinished();
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path helloPath = new Path();
    private final Path partialHello = new Path();
    private PathMeasure helloMeasure;
    private float helloLen = 0f;

    private float progress = 0f; // 0..1 over ~3.4s
    private ValueAnimator animator;
    private Listener listener;

    private int lastW = 0, lastH = 0;

    public BootView(Context context) {
        super(context);
        setBackgroundColor(Color.BLACK);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);

        textPaint.setTypeface(UiHelpers.iosFontLight());
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(0xB8FFFFFF);
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void start() {
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(3600);
        animator.setInterpolator(new PathInterpolator(0.25f, 0.1f, 0.25f, 1f));
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator va) {
                progress = (Float) va.getAnimatedValue();
                invalidate();
            }
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (listener != null) listener.onBootFinished();
            }
        });
        animator.start();
    }

    public void stop() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    private void buildHelloPath(float w, float h) {
        helloPath.reset();
        float cx = w * 0.5f;
        float cy = h * 0.49f;
        float s = Math.min(w, h) * 0.0020f; // unit scale

        // Continuous cursive "hello" strokes
        float ox = cx - 155 * s;
        float oy = cy + 28 * s;

        // h
        helloPath.moveTo(ox + 0 * s, oy - 32 * s);
        helloPath.cubicTo(ox + 28 * s, oy - 55 * s, ox + 46 * s, oy - 98 * s, ox + 30 * s, oy - 102 * s);
        helloPath.cubicTo(ox + 16 * s, oy - 105 * s, ox + 12 * s, oy - 48 * s, ox + 8 * s, oy + 0 * s);
        helloPath.cubicTo(ox + 18 * s, oy - 34 * s, ox + 44 * s, oy - 48 * s, ox + 52 * s, oy - 24 * s);
        helloPath.cubicTo(ox + 58 * s, oy - 4 * s, ox + 64 * s, oy + 8 * s, ox + 88 * s, oy - 10 * s);

        // e
        helloPath.cubicTo(ox + 114 * s, oy - 28 * s, ox + 124 * s, oy - 50 * s, ox + 104 * s, oy - 52 * s);
        helloPath.cubicTo(ox + 84 * s, oy - 54 * s, ox + 78 * s, oy - 10 * s, ox + 108 * s, oy - 2 * s);
        helloPath.cubicTo(ox + 132 * s, oy + 4 * s, ox + 150 * s, oy - 28 * s, ox + 160 * s, oy - 54 * s);

        // l1
        helloPath.cubicTo(ox + 174 * s, oy - 90 * s, ox + 170 * s, oy - 106 * s, ox + 158 * s, oy - 102 * s);
        helloPath.cubicTo(ox + 144 * s, oy - 96 * s, ox + 140 * s, oy - 26 * s, ox + 156 * s, oy - 4 * s);
        helloPath.cubicTo(ox + 170 * s, oy + 12 * s, ox + 196 * s, oy - 22 * s, ox + 206 * s, oy - 54 * s);

        // l2
        helloPath.cubicTo(ox + 220 * s, oy - 90 * s, ox + 216 * s, oy - 106 * s, ox + 204 * s, oy - 102 * s);
        helloPath.cubicTo(ox + 190 * s, oy - 96 * s, ox + 186 * s, oy - 26 * s, ox + 202 * s, oy - 4 * s);
        helloPath.cubicTo(ox + 216 * s, oy + 12 * s, ox + 236 * s, oy - 22 * s, ox + 244 * s, oy - 38 * s);

        // o
        helloPath.cubicTo(ox + 256 * s, oy - 56 * s, ox + 290 * s, oy - 56 * s, ox + 294 * s, oy - 26 * s);
        helloPath.cubicTo(ox + 298 * s, oy + 4 * s, ox + 266 * s, oy + 14 * s, ox + 252 * s, oy - 10 * s);
        helloPath.cubicTo(ox + 242 * s, oy - 28 * s, ox + 262 * s, oy - 52 * s, ox + 292 * s, oy - 44 * s);
        helloPath.cubicTo(ox + 310 * s, oy - 39 * s, ox + 322 * s, oy - 28 * s, ox + 332 * s, oy - 30 * s);

        helloMeasure = new PathMeasure(helloPath, false);
        helloLen = helloMeasure.getLength();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;
        if (w != lastW || h != lastH) {
            lastW = w;
            lastH = h;
            buildHelloPath(w, h);
        }

        float cx = w * 0.5f;
        float cy = h * 0.44f;

        // Pure OLED black
        canvas.drawColor(Color.BLACK);

        // Phase 1: Boot emblem + loading bar (0.0 -> 0.56)
        if (progress < 0.60f) {
            float logoAlpha;
            if (progress < 0.14f) {
                logoAlpha = progress / 0.14f;
            } else if (progress > 0.46f) {
                logoAlpha = Math.max(0f, 1f - (progress - 0.46f) / 0.12f);
            } else {
                logoAlpha = 1f;
            }
            float scale = 0.88f + 0.12f * Math.min(1f, progress / 0.18f);

            // Subtle radiant glow behind logo
            paint.setShader(new RadialGradient(cx, cy, w * 0.34f,
                    ThemeEngine.withAlpha(0xFFE8D5B7, Math.round(logoAlpha * 48)),
                    0x00000000, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, w * 0.34f, paint);
            paint.setShader(null);

            canvas.save();
            canvas.translate(cx, cy);
            canvas.scale(scale, scale);

            drawBootEmblem(canvas, Math.min(w, h) * 0.105f, logoAlpha);
            canvas.restore();

            // Sleek rounded white boot progress bar (appears from 0.10 to 0.52)
            float barAlpha = Math.min(1f, Math.max(0f, (progress - 0.08f) / 0.08f));
            if (progress > 0.46f) {
                barAlpha *= Math.max(0f, 1f - (progress - 0.46f) / 0.10f);
            }
            if (barAlpha > 0.01f) {
                float barW = w * 0.42f;
                float barH = UiHelpers.dpf(getContext(), 4.5f);
                float barY = cy + Math.min(w, h) * 0.22f;
                float left = cx - barW * 0.5f;

                paint.setColor(ThemeEngine.withAlpha(0xFFFFFFFF, Math.round(barAlpha * 60)));
                canvas.drawRoundRect(new RectF(left, barY, left + barW, barY + barH), barH, barH, paint);

                float rawFill = Math.max(0f, Math.min(1f, (progress - 0.10f) / 0.35f));
                // Smooth stepped boot easing like a real iPhone boot bar
                float eased = (float) Math.pow(rawFill, 0.72f);
                paint.setColor(ThemeEngine.withAlpha(0xFFFFFFFF, Math.round(barAlpha * 245)));
                canvas.drawRoundRect(new RectF(left, barY, left + barW * eased, barY + barH), barH, barH, paint);
            }
        }

        // Phase 2: Radiant cursive "hello" welcome (0.50 -> 1.00)
        if (progress > 0.48f) {
            float helloT = Math.min(1f, (progress - 0.50f) / 0.34f);
            float outAlpha = 1f;
            if (progress > 0.90f) {
                outAlpha = Math.max(0f, 1f - (progress - 0.90f) / 0.10f);
            }

            // Ambient liquid titanium glow behind "hello"
            paint.setShader(new RadialGradient(cx, h * 0.49f, w * 0.55f,
                    ThemeEngine.withAlpha(0xFF0A84FF, Math.round(outAlpha * helloT * 52)),
                    0x00000000, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, h * 0.49f, w * 0.55f, paint);
            paint.setShader(null);

            if (helloMeasure != null && helloLen > 0f) {
                partialHello.reset();
                float drawEnd = helloLen * new DecelerateInterpolator(1.3f).getInterpolation(helloT);
                helloMeasure.getSegment(0, drawEnd, partialHello, true);

                strokePaint.setStrokeWidth(Math.max(8f, Math.min(w, h) * 0.017f));
                strokePaint.setShader(new LinearGradient(
                        w * 0.18f, h * 0.44f, w * 0.82f, h * 0.54f,
                        new int[]{0xFFE6A566, 0xFFFF7AA2, 0xFF7B61FF, 0xFF38BDF8, 0xFFFFFFFF},
                        null, Shader.TileMode.CLAMP));
                strokePaint.setAlpha(Math.round(outAlpha * 255));
                canvas.drawPath(partialHello, strokePaint);
                strokePaint.setShader(null);
            }

            float subAlpha = Math.max(0f, Math.min(1f, (progress - 0.68f) / 0.14f)) * outAlpha;
            if (subAlpha > 0.01f) {
                textPaint.setTextSize(UiHelpers.dpf(getContext(), 15f));
                textPaint.setLetterSpacing(0.18f);
                textPaint.setColor(ThemeEngine.withAlpha(0xFFFFFFFF, Math.round(subAlpha * 195)));
                canvas.drawText("iPHONE 18 PRO MAX", cx, h * 0.61f, textPaint);

                textPaint.setTextSize(UiHelpers.dpf(getContext(), 12f));
                textPaint.setLetterSpacing(0.06f);
                textPaint.setColor(ThemeEngine.withAlpha(0xFF98989F, Math.round(subAlpha * 180)));
                canvas.drawText("Safe UI Mode · Tap to skip", cx, h * 0.91f, textPaint);
            }
        }
    }

    /** Clean metallic glowing silhouette emblem for the new-phone startup feel. */
    private void drawBootEmblem(Canvas c, float r, float alpha) {
        int a = Math.round(alpha * 255);
        paint.setShader(new LinearGradient(-r, -r, r, r,
                ThemeEngine.withAlpha(0xFFFFFFFF, a),
                ThemeEngine.withAlpha(0xFFD6DCE5, a),
                Shader.TileMode.CLAMP));

        // Sleek sculpted rounded fruit-inspired geometric emblem with leaf crest
        Path body = new Path();
        body.moveTo(0, -r * 0.52f);
        body.cubicTo(r * 0.30f, -r * 0.80f, r * 0.84f, -r * 0.62f, r * 0.84f, -r * 0.04f);
        body.cubicTo(r * 0.84f, r * 0.52f, r * 0.44f, r * 0.94f, r * 0.16f, r * 0.90f);
        body.cubicTo(r * 0.06f, r * 0.88f, -r * 0.06f, r * 0.88f, -r * 0.16f, r * 0.90f);
        body.cubicTo(-r * 0.44f, r * 0.94f, -r * 0.84f, r * 0.52f, -r * 0.84f, -r * 0.04f);
        body.cubicTo(-r * 0.84f, -r * 0.62f, -r * 0.30f, -r * 0.80f, 0, -r * 0.52f);
        body.close();
        c.drawPath(body, paint);

        // Crescent notch highlight (pure black)
        paint.setShader(null);
        paint.setColor(Color.BLACK);
        c.drawCircle(r * 0.78f, -r * 0.12f, r * 0.28f, paint);

        // Leaf crest
        paint.setShader(new LinearGradient(-r * 0.1f, -r * 1.15f, r * 0.4f, -r * 0.65f,
                ThemeEngine.withAlpha(0xFFFFFFFF, a),
                ThemeEngine.withAlpha(0xFFE8D5B7, a),
                Shader.TileMode.CLAMP));
        Path leaf = new Path();
        leaf.moveTo(0, -r * 0.68f);
        leaf.cubicTo(0, -r * 1.02f, r * 0.26f, -r * 1.18f, r * 0.38f, -r * 1.12f);
        leaf.cubicTo(r * 0.38f, -r * 0.84f, r * 0.16f, -r * 0.66f, 0, -r * 0.68f);
        leaf.close();
        c.drawPath(leaf, paint);
        paint.setShader(null);
    }
}
