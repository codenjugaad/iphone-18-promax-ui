package com.iphone18.promax.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** iOS App Library page — groups every installed app into sleek frosted category folders. */
public final class AppLibraryOverlay extends LinearLayout {
    public interface Listener {
        void onAppSelected(AppInfo app);
        void onSearchRequested();
    }

    private final GridLayout folderGrid;
    private Listener listener;

    public AppLibraryOverlay(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setPadding(UiHelpers.dp(context, 16), UiHelpers.dp(context, 62),
                UiHelpers.dp(context, 16), UiHelpers.dp(context, 24));

        // Search pill at top
        TextView searchBar = new TextView(context);
        searchBar.setText("⌕  App Library");
        searchBar.setTextColor(0xD8FFFFFF);
        searchBar.setTextSize(15.5f);
        searchBar.setTypeface(UiHelpers.iosFontMedium());
        searchBar.setGravity(Gravity.CENTER);
        searchBar.setPadding(UiHelpers.dp(context, 16), UiHelpers.dp(context, 11),
                UiHelpers.dp(context, 16), UiHelpers.dp(context, 11));
        searchBar.setBackground(ThemeEngine.glassCard(context, 18f, true, true));
        searchBar.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UiHelpers.hapticTap(v);
                if (listener != null) listener.onSearchRequested();
            }
        });
        addView(searchBar);

        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = UiHelpers.dp(context, 14);

        folderGrid = new GridLayout(context);
        folderGrid.setColumnCount(2);
        scroll.addView(folderGrid);
        addView(scroll, slp);
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void bindApps(List<AppInfo> apps) {
        folderGrid.removeAllViews();
        if (apps == null) return;

        Map<String, List<AppInfo>> groups = new LinkedHashMap<>();
        String[] order = {"Utilities", "Social", "Productivity", "Entertainment", "Finance & Shop", "Games", "Other Apps"};
        for (String key : order) groups.put(key, new ArrayList<AppInfo>());
        for (AppInfo app : apps) {
            List<AppInfo> bucket = groups.get(app.category);
            if (bucket == null) bucket = groups.get("Other Apps");
            bucket.add(app);
        }

        Context ctx = getContext();
        for (Map.Entry<String, List<AppInfo>> entry : groups.entrySet()) {
            final List<AppInfo> items = entry.getValue();
            if (items.isEmpty()) continue;

            LinearLayout wrapper = new LinearLayout(ctx);
            wrapper.setOrientation(VERTICAL);
            wrapper.setGravity(Gravity.CENTER_HORIZONTAL);

            GridLayout card = new GridLayout(ctx);
            card.setColumnCount(2);
            card.setRowCount(2);
            card.setPadding(UiHelpers.dp(ctx, 12), UiHelpers.dp(ctx, 12),
                    UiHelpers.dp(ctx, 12), UiHelpers.dp(ctx, 12));
            card.setBackground(ThemeEngine.glassCard(ctx, 26f, true, true));

            int max = Math.min(4, items.size());
            for (int i = 0; i < max; i++) {
                final AppInfo app = items.get(i);
                ImageView iv = new ImageView(ctx);
                iv.setImageBitmap(app.squircleIcon);
                iv.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        UiHelpers.hapticTap(v);
                        UiHelpers.bounceTap(v);
                        if (listener != null) listener.onAppSelected(app);
                    }
                });
                GridLayout.LayoutParams ilp = new GridLayout.LayoutParams();
                ilp.width = UiHelpers.dp(ctx, 56);
                ilp.height = UiHelpers.dp(ctx, 56);
                int m = UiHelpers.dp(ctx, 6);
                ilp.setMargins(m, m, m, m);
                card.addView(iv, ilp);
            }

            wrapper.addView(card, new LinearLayout.LayoutParams(
                    LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

            TextView label = new TextView(ctx);
            label.setText(entry.getKey() + " (" + items.size() + ")");
            label.setTextColor(0xEEFFFFFF);
            label.setTextSize(12.5f);
            label.setTypeface(UiHelpers.iosFontMedium());
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                    LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            llp.topMargin = UiHelpers.dp(ctx, 6);
            llp.bottomMargin = UiHelpers.dp(ctx, 12);
            wrapper.addView(label, llp);

            GridLayout.LayoutParams wlp = new GridLayout.LayoutParams();
            wlp.width = 0;
            wlp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            folderGrid.addView(wrapper, wlp);
        }
    }
}
