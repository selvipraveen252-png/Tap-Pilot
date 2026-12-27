package com.tappilot;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

class Ui {
    static final int ROAD = 0xF2181B22, YELLOW = 0xFFFFC400, WHITE = 0xFFFFFFFF, RED = 0xFFE5484D;

    static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable box(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius);
        return g;
    }

    static TextView button(Context c, String text, int bg, int fg) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextColor(fg);
        t.setTextSize(16);
        t.setGravity(17);
        t.setMinWidth(dp(c, 52));
        t.setMinHeight(dp(c, 48));
        t.setPadding(dp(c, 10), 0, dp(c, 10), 0);
        t.setBackground(box(bg, dp(c, 14)));
        return t;
    }
}
