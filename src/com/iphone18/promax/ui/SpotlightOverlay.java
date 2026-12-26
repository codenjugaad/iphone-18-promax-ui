package com.iphone18.promax.ui;

import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Instant iOS Spotlight Search overlay across all installed Android apps + quick web search. */
public final class SpotlightOverlay extends FrameLayout {
    public interface Listener {
        void onAppSelected(AppInfo app);
    }

    private final EditText searchInput;
    private final LinearLayout resultsList;
    private List<AppInfo> allApps = new ArrayList<>();
    private Listener listener;

    public SpotlightOverlay(Context context) {
        super(context);
        setBackgroundColor(0xD80A0A0F);
        setVisibility(GONE);
        setClickable(true);

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(UiHelpers.dp(context, 18), UiHelpers.dp(context, 58),
                UiHelpers.dp(context, 18), UiHelpers.dp(context, 24));

        // Top search bar row
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        searchInput = new EditText(context);
        searchInput.setHint("Search apps or the web…");
        searchInput.setHintTextColor(0x99FFFFFF);
        searchInput.setTextColor(Color.WHITE);
        searchInput.setTextSize(16f);
        searchInput.setSingleLine(true);
        searchInput.setPadding(UiHelpers.dp(context, 16), UiHelpers.dp(context, 12),
                UiHelpers.dp(context, 16), UiHelpers.dp(context, 12));
        searchInput.setBackground(ThemeEngine.glassCard(context, 18f, true, false));
        bar.addView(searchInput, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        TextView cancel = new TextView(context);
        cancel.setText("Cancel");
        cancel.setTextColor(0xFF0A84FF);
        cancel.setTextSize(15.5f);
        cancel.setTypeface(UiHelpers.iosFontMedium());
        cancel.setPadding(UiHelpers.dp(context, 12), UiHelpers.dp(context, 8),
                UiHelpers.dp(context, 4), UiHelpers.dp(context, 8));
        cancel.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                hide();
            }
        });
        bar.addView(cancel);
        container.addView(bar);

        ScrollView scroll = new ScrollView(context);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = UiHelpers.dp(context, 14);
        resultsList = new LinearLayout(context);
        resultsList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(resultsList);
        container.addView(scroll, slp);

        addView(container, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderResults(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void setApps(List<AppInfo> apps) {
        this.allApps = apps != null ? apps : new ArrayList<AppInfo>();
        renderResults(searchInput.getText().toString());
    }

    public void show() {
        searchInput.setText("");
        renderResults("");
        setVisibility(VISIBLE);
        setAlpha(0f);
        animate().alpha(1f).setDuration(180).start();
        searchInput.requestFocus();
        InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.showSoftInput(searchInput, InputMethodManager.SHOW_IMPLICIT);
    }

    public void hide() {
        InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
        animate().alpha(0f).setDuration(150).withEndAction(new Runnable() {
            @Override
            public void run() {
                setVisibility(GONE);
            }
        }).start();
    }

    private void renderResults(String raw) {
        resultsList.removeAllViews();
        final String q = raw.trim().toLowerCase(Locale.ROOT);
        Context ctx = getContext();

        int shown = 0;
        for (final AppInfo app : allApps) {
            if (q.isEmpty() || app.label.toLowerCase(Locale.ROOT).contains(q)) {
                LinearLayout row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(UiHelpers.dp(ctx, 12), UiHelpers.dp(ctx, 10),
                        UiHelpers.dp(ctx, 12), UiHelpers.dp(ctx, 10));
                row.setBackground(ThemeEngine.solidCard(ctx, 0x22FFFFFF, 16f, 0));

                ImageView icon = new ImageView(ctx);
                icon.setImageBitmap(app.squircleIcon);
                row.addView(icon, new LinearLayout.LayoutParams(UiHelpers.dp(ctx, 44), UiHelpers.dp(ctx, 44)));

                LinearLayout txt = new LinearLayout(ctx);
                txt.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
                tlp.leftMargin = UiHelpers.dp(ctx, 14);
                TextView name = new TextView(ctx);
                name.setText(app.label);
                name.setTextColor(Color.WHITE);
                name.setTextSize(15.5f);
                name.setTypeface(UiHelpers.iosFontMedium());
                txt.addView(name);
                TextView cat = new TextView(ctx);
                cat.setText(app.category);
                cat.setTextColor(0xFF98989F);
                cat.setTextSize(12f);
                txt.addView(cat);
                row.addView(txt, tlp);

                row.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        UiHelpers.hapticTap(v);
                        hide();
                        if (listener != null) listener.onAppSelected(app);
                    }
                });

                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = UiHelpers.dp(ctx, 8);
                resultsList.addView(row, rlp);
                shown++;
                if (q.isEmpty() && shown >= 12) break;
            }
        }

        if (!q.isEmpty()) {
            TextView webRow = new TextView(ctx);
            webRow.setText("Search the web for \"" + raw.trim() + "\"  ↗");
            webRow.setTextColor(0xFF38BDF8);
            webRow.setTextSize(14.5f);
            webRow.setTypeface(UiHelpers.iosFontMedium());
            webRow.setPadding(UiHelpers.dp(ctx, 16), UiHelpers.dp(ctx, 14),
                    UiHelpers.dp(ctx, 16), UiHelpers.dp(ctx, 14));
            webRow.setBackground(ThemeEngine.solidCard(ctx, 0x260A84FF, 16f, 0x440A84FF));
            webRow.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        String enc = URLEncoder.encode(raw.trim(), "UTF-8");
                        UiHelpers.openBrowser(getContext(), "https://www.google.com/search?q=" + enc);
                        hide();
                    } catch (Exception ignored) {}
                }
            });
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            wlp.topMargin = UiHelpers.dp(ctx, 6);
            resultsList.addView(webRow, wlp);
        }
    }
}
