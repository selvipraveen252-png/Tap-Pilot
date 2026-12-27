package com.tappilot;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.time.LocalDate;

public class MainActivity extends Activity {
    private TextView status, total;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 20);
        root.setPadding(p, p * 2, p, p);

        root.addView(text("TapPilot", 36, Ui.YELLOW));

        LinearLayout clicker = card(root);
        status = text("", 18, Ui.WHITE);
        clicker.addView(status);
        button(clicker, "Accessibility settings", () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        button(clicker, "Show floating panel", () -> {
            if (AutoService.instance != null) AutoService.instance.show();
        });

        LinearLayout money = card(root);
        total = text("", 24, Ui.WHITE);
        money.addView(total);
        EditText fare = new EditText(this);
        fare.setHint("Ride fare in ₹");
        fare.setInputType(InputType.TYPE_CLASS_NUMBER);
        fare.setTextColor(Ui.WHITE);
        fare.setHintTextColor(0xFF9AA3B2);
        money.addView(fare);
        button(money, "Add ride", () -> {
            String v = fare.getText().toString();
            if (v.isEmpty() || v.length() > 6) return;
            SharedPreferences s = today();
            s.edit().putInt("sum", s.getInt("sum", 0) + Integer.parseInt(v))
                    .putInt("rides", s.getInt("rides", 0) + 1).apply();
            fare.setText("");
            refresh();
        });
        button(money, "Clear today", () -> {
            today().edit().clear().apply();
            refresh();
        });

        root.addView(text("Targets: tap one to switch between tap, hold, swipe up and swipe right.", 15, 0xFF9AA3B2));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF10131A);
        scroll.addView(root);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private SharedPreferences today() {
        return getSharedPreferences("day-" + LocalDate.now(), 0);
    }

    private void refresh() {
        status.setText(AutoService.instance != null ? "● Clicker ready" : "○ Clicker is off");
        SharedPreferences s = today();
        total.setText("Today: ₹" + s.getInt("sum", 0) + "  |  Rides: " + s.getInt("rides", 0));
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private LinearLayout card(LinearLayout root) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(Ui.box(0xFF1E232E, Ui.dp(this, 18)));
        int p = Ui.dp(this, 16);
        c.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = p;
        lp.bottomMargin = p;
        root.addView(c, lp);
        return c;
    }

    private void button(LinearLayout parent, String label, Runnable action) {
        TextView t = Ui.button(this, label, Ui.YELLOW, 0xFF181B22);
        t.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = Ui.dp(this, 12);
        parent.addView(t, lp);
    }
}
