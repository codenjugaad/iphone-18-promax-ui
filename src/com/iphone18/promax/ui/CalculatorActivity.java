package com.iphone18.promax.ui;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.DecimalFormat;

public class CalculatorActivity extends Activity {
    private TextView historyView;
    private TextView displayView;
    private String current = "0";
    private double stored = 0;
    private String pendingOp = "";
    private boolean resetNext = false;
    private final DecimalFormat fmt = new DecimalFormat("0.##########");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiHelpers.enableEdgeToEdge(this, true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(UiHelpers.dp(this, 16), UiHelpers.dp(this, 48),
                UiHelpers.dp(this, 16), UiHelpers.dp(this, 24));

        // Top close pill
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

        // Display spacer
        LinearLayout disp = new LinearLayout(this);
        disp.setOrientation(LinearLayout.VERTICAL);
        disp.setGravity(Gravity.BOTTOM | Gravity.END);
        disp.setPadding(UiHelpers.dp(this, 8), 0, UiHelpers.dp(this, 8), UiHelpers.dp(this, 18));

        historyView = new TextView(this);
        historyView.setText("");
        historyView.setTextColor(0xFF98989F);
        historyView.setTextSize(22f);
        historyView.setGravity(Gravity.END);
        disp.addView(historyView);

        displayView = new TextView(this);
        displayView.setText("0");
        displayView.setTextColor(Color.WHITE);
        displayView.setTextSize(68f);
        displayView.setTypeface(UiHelpers.iosFontLight());
        displayView.setSingleLine(true);
        displayView.setGravity(Gravity.END);
        disp.addView(displayView);

        root.addView(disp, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        String[] keys = {
                "AC", "±", "%", "÷",
                "7", "8", "9", "×",
                "4", "5", "6", "−",
                "1", "2", "3", "+",
                "⌫", "0", ".", "="
        };

        for (final String k : keys) {
            int bg = 0xFF333336;
            int fg = Color.WHITE;
            if (k.equals("AC") || k.equals("±") || k.equals("%")) {
                bg = 0xFFA5A5A5;
                fg = Color.BLACK;
            } else if (k.equals("÷") || k.equals("×") || k.equals("−") || k.equals("+") || k.equals("=")) {
                bg = 0xFFFF9F0A;
                fg = Color.WHITE;
            }
            TextView btn = new TextView(this);
            btn.setText(k);
            btn.setTextColor(fg);
            btn.setTextSize(k.equals("AC") || k.equals("⌫") ? 24f : 30f);
            btn.setTypeface(UiHelpers.iosFontMedium());
            btn.setGravity(Gravity.CENTER);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(bg);
            btn.setBackground(circle);
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    UiHelpers.hapticTap(v);
                    UiHelpers.bounceTap(v);
                    onKey(k);
                }
            });

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0;
            lp.height = UiHelpers.dp(this, 78);
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            int m = UiHelpers.dp(this, 6);
            lp.setMargins(m, m, m, m);
            grid.addView(btn, lp);
        }
        root.addView(grid);

        View homeBar = new View(this);
        homeBar.setBackground(ThemeEngine.pill(this, 0xCCFFFFFF, 0));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                UiHelpers.dp(this, 134), UiHelpers.dp(this, 5));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = UiHelpers.dp(this, 18);
        root.addView(homeBar, hlp);

        setContentView(root);
    }

    private void onKey(String k) {
        try {
            switch (k) {
                case "AC":
                    current = "0";
                    stored = 0;
                    pendingOp = "";
                    resetNext = false;
                    historyView.setText("");
                    break;
                case "⌫":
                    if (current.length() > 1) current = current.substring(0, current.length() - 1);
                    else current = "0";
                    break;
                case "±":
                    if (!current.equals("0")) {
                        if (current.startsWith("-")) current = current.substring(1);
                        else current = "-" + current;
                    }
                    break;
                case "%":
                    current = fmt.format(Double.parseDouble(current) / 100.0);
                    break;
                case "+":
                case "−":
                case "×":
                case "÷":
                    if (!pendingOp.isEmpty() && !resetNext) {
                        compute();
                    } else {
                        stored = Double.parseDouble(current);
                    }
                    pendingOp = k;
                    resetNext = true;
                    historyView.setText(fmt.format(stored) + " " + k);
                    break;
                case "=":
                    if (!pendingOp.isEmpty()) {
                        historyView.setText(fmt.format(stored) + " " + pendingOp + " " + current + " =");
                        compute();
                        pendingOp = "";
                        resetNext = true;
                    }
                    break;
                case ".":
                    if (resetNext) {
                        current = "0.";
                        resetNext = false;
                    } else if (!current.contains(".")) {
                        current += ".";
                    }
                    break;
                default:
                    if (resetNext || current.equals("0")) {
                        current = k;
                        resetNext = false;
                    } else if (current.length() < 12) {
                        current += k;
                    }
                    break;
            }
        } catch (Exception e) {
            current = "Error";
            pendingOp = "";
            resetNext = true;
        }
        displayView.setText(current);
        displayView.setTextSize(current.length() > 8 ? 44f : (current.length() > 6 ? 54f : 68f));
    }

    private void compute() {
        double val = Double.parseDouble(current);
        double res = stored;
        switch (pendingOp) {
            case "+": res = stored + val; break;
            case "−": res = stored - val; break;
            case "×": res = stored * val; break;
            case "÷": res = (val == 0) ? Double.NaN : stored / val; break;
        }
        if (Double.isNaN(res) || Double.isInfinite(res)) {
            current = "Error";
        } else {
            current = fmt.format(res);
            stored = res;
        }
    }
}
