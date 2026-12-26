package com.iphone18.promax.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Interactive iPhone 18 Pro Max Dynamic Island pill.
 * Tap to expand with elastic spring animation, showing live status, flashlight, Control Center, and quick Exit UI.
 */
public final class DynamicIslandView extends FrameLayout {
    public interface Listener {
        void onControlCenterRequested();
        void onExitUiRequested();
        void onTorchToggled(boolean on);
    }

    private final View pillBg;
    private final LinearLayout compactRow;
    private final TextView compactLabel;
    private final View lensDot;
    private final LinearLayout expandedContent;
    private final TextView statusTitle;
    private final TextView statusSub;
    private final TextView torchChip;
    private boolean expanded = false;
    private Listener listener;

    private final int compactW;
    private final int compactH;
    private final int expandedW;
    private final int expandedH;

    public DynamicIslandView(Context context) {
        super(context);
        compactW = UiHelpers.dp(context, 126);
        compactH = UiHelpers.dp(context, 34);
        expandedW = UiHelpers.dp(context, 326);
        expandedH = UiHelpers.dp(context, 118);

        pillBg = new View(context);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF000000);
        bg.setCornerRadius(UiHelpers.dpf(context, 32));
        bg.setStroke(Math.max(1, UiHelpers.dp(context, 0.9f)), 0x3DFFFFFF);
        pillBg.setBackground(bg);
        addView(pillBg, new LayoutParams(compactW, compactH, Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        setElevation(UiHelpers.dpf(context, 18));

        // Compact content
        compactRow = new LinearLayout(context);
        compactRow.setOrientation(LinearLayout.HORIZONTAL);
        compactRow.setGravity(Gravity.CENTER_VERTICAL);
        compactRow.setPadding(UiHelpers.dp(context, 12), 0, UiHelpers.dp(context, 12), 0);

        compactLabel = new TextView(context);
        compactLabel.setText("18 Pro");
        compactLabel.setTextColor(0xFFE5C491);
        compactLabel.setTextSize(10.5f);
        compactLabel.setTypeface(UiHelpers.iosFont(true));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        compactRow.addView(compactLabel, lp);

        lensDot = new View(context);
        GradientDrawable lens = new GradientDrawable();
        lens.setShape(GradientDrawable.OVAL);
        lens.setColor(0xFF141824);
        lens.setStroke(UiHelpers.dp(context, 1.5f), 0x5538BDF8);
        lensDot.setBackground(lens);
        compactRow.addView(lensDot, new LinearLayout.LayoutParams(UiHelpers.dp(context, 12), UiHelpers.dp(context, 12)));
        addView(compactRow, new LayoutParams(compactW, compactH, Gravity.TOP | Gravity.CENTER_HORIZONTAL));

        // Expanded content
        expandedContent = new LinearLayout(context);
        expandedContent.setOrientation(LinearLayout.VERTICAL);
        expandedContent.setPadding(UiHelpers.dp(context, 18), UiHelpers.dp(context, 14),
                UiHelpers.dp(context, 18), UiHelpers.dp(context, 14));
        expandedContent.setAlpha(0f);
        expandedContent.setVisibility(GONE);

        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        View avatarDot = new View(context);
        avatarDot.setBackground(ThemeEngine.pill(context, 0xFF34C759, 0x44FFFFFF));
        header.addView(avatarDot, new LinearLayout.LayoutParams(UiHelpers.dp(context, 10), UiHelpers.dp(context, 10)));

        LinearLayout titles = new LinearLayout(context);
        titles.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = UiHelpers.dp(context, 10);

        statusTitle = new TextView(context);
        statusTitle.setText("iPhone 18 Pro Max UI");
        statusTitle.setTextColor(Color.WHITE);
        statusTitle.setTextSize(14f);
        statusTitle.setTypeface(UiHelpers.iosFont(true));
        titles.addView(statusTitle);

        statusSub = new TextView(context);
        statusSub.setText("Safe mode · Battery " + UiHelpers.getBatteryPercent(context) + "%");
        statusSub.setTextColor(0xFF98989F);
        statusSub.setTextSize(11.5f);
        titles.addView(statusSub);

        header.addView(titles, tlp);

        TextView closeHint = new TextView(context);
        closeHint.setText("⌃");
        closeHint.setTextColor(0xAAFFFFFF);
        closeHint.setTextSize(16f);
        header.addView(closeHint);
        expandedContent.addView(header);

        // Quick Action chips row
        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, UiHelpers.dp(context, 38));
        alp.topMargin = UiHelpers.dp(context, 14);
        expandedContent.addView(actions, alp);

        torchChip = makeChip(context, "Flash", 0xFF2C2C2E, Color.WHITE);
        torchChip.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                boolean on = UiHelpers.toggleTorch(getContext());
                updateTorchChip(on);
                if (listener != null) listener.onTorchToggled(on);
            }
        });
        actions.addView(torchChip, chipLp(0));

        TextView ccChip = makeChip(context, "Controls", 0xFF0A84FF, Color.WHITE);
        ccChip.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                collapse();
                if (listener != null) listener.onControlCenterRequested();
            }
        });
        actions.addView(ccChip, chipLp(UiHelpers.dp(context, 8)));

        TextView offChip = makeChip(context, "OFF UI", 0xFFFF453A, Color.WHITE);
        offChip.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                collapse();
                if (listener != null) listener.onExitUiRequested();
            }
        });
        actions.addView(offChip, chipLp(UiHelpers.dp(context, 8)));

        addView(expandedContent, new LayoutParams(expandedW, expandedH, Gravity.TOP | Gravity.CENTER_HORIZONTAL));

        setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                toggle();
            }
        });
    }

    private LinearLayout.LayoutParams chipLp(int leftMargin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1f);
        lp.leftMargin = leftMargin;
        return lp;
    }

    private TextView makeChip(Context ctx, String text, int bg, int fg) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(fg);
        tv.setTextSize(12.5f);
        tv.setTypeface(UiHelpers.iosFont(true));
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(ThemeEngine.pill(ctx, bg, 0x22FFFFFF));
        return tv;
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void updateTorchChip(boolean on) {
        torchChip.setText(on ? "Flash ON" : "Flash");
        torchChip.setBackground(ThemeEngine.pill(getContext(),
                on ? 0xFFFFFFFF : 0xFF2C2C2E, 0x22FFFFFF));
        torchChip.setTextColor(on ? 0xFF000000 : Color.WHITE);
    }

    public void flashMessage(String label) {
        compactLabel.setText(label);
        pillBg.animate().scaleX(1.12f).scaleY(1.08f).setDuration(140).withEndAction(new Runnable() {
            @Override
            public void run() {
                pillBg.animate().scaleX(1f).scaleY(1f).setDuration(240)
                        .setInterpolator(new OvershootInterpolator(2.5f)).start();
            }
        }).start();
        postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!expanded) compactLabel.setText("18 Pro");
            }
        }, 2000);
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void toggle() {
        if (expanded) collapse();
        else expand();
    }

    public void expand() {
        if (expanded) return;
        expanded = true;
        int pct = UiHelpers.getBatteryPercent(getContext());
        boolean chg = UiHelpers.isCharging(getContext());
        statusSub.setText((chg ? "Charging · " : "Active · ") + pct + "% Battery");
        updateTorchChip(UiHelpers.isTorchOn());

        LayoutParams bgLp = (LayoutParams) pillBg.getLayoutParams();
        bgLp.width = expandedW;
        bgLp.height = expandedH;
        pillBg.setLayoutParams(bgLp);
        pillBg.setScaleX((float) compactW / expandedW);
        pillBg.setScaleY((float) compactH / expandedH);
        pillBg.animate().scaleX(1f).scaleY(1f).setDuration(300)
                .setInterpolator(new OvershootInterpolator(1.35f)).start();

        compactRow.setVisibility(GONE);
        expandedContent.setVisibility(VISIBLE);
        expandedContent.setAlpha(0f);
        expandedContent.animate().alpha(1f).setStartDelay(70).setDuration(200).start();
    }

    public void collapse() {
        if (!expanded) return;
        expanded = false;
        expandedContent.animate().alpha(0f).setDuration(120).withEndAction(new Runnable() {
            @Override
            public void run() {
                expandedContent.setVisibility(GONE);
            }
        }).start();

        pillBg.animate().scaleX((float) compactW / expandedW).scaleY((float) compactH / expandedH)
                .setDuration(220).withEndAction(new Runnable() {
            @Override
            public void run() {
                LayoutParams bgLp = (LayoutParams) pillBg.getLayoutParams();
                bgLp.width = compactW;
                bgLp.height = compactH;
                pillBg.setLayoutParams(bgLp);
                pillBg.setScaleX(1f);
                pillBg.setScaleY(1f);
                compactRow.setVisibility(VISIBLE);
            }
        }).start();
    }
}
