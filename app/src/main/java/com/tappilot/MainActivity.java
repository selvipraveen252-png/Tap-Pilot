package com.tappilot;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF181B22);
        int p = Ui.dp(this, 24);
        root.setPadding(p, p * 2, p, p);

        add(root, text("TapPilot", 40, Ui.YELLOW));
        add(root, text("1. Turn on TapPilot in Accessibility.\n2. Drag the yellow target over the button.\n3. Set the speed and press Start.\n\nTap a target to change it: tap, hold (H), swipe up or swipe right.\nAuto-stop: 5, 10 or 30 minutes.", 17, Ui.WHITE));

        TextView enable = Ui.button(this, "Open accessibility settings", Ui.YELLOW, 0xFF181B22);
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        add(root, enable);

        TextView show = Ui.button(this, "Show floating panel", 0xFF2B303B, Ui.WHITE);
        show.setOnClickListener(v -> {
            if (AutoService.instance != null) AutoService.instance.show();
            else Toast.makeText(this, "Turn on TapPilot in Accessibility first", Toast.LENGTH_LONG).show();
        });
        add(root, show);
        setContentView(root);
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private void add(LinearLayout root, TextView v) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = Ui.dp(this, 20);
        root.addView(v, lp);
    }
}
