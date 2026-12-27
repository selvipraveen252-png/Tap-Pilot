package com.tappilot;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public class SplashActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable open = () -> {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(17);
        root.setBackgroundColor(0xFF10131A);
        ImageView logo = new ImageView(this);
        logo.setImageResource(getApplicationInfo().icon);
        root.addView(logo, Ui.dp(this, 120), Ui.dp(this, 120));
        TextView name = new TextView(this);
        name.setText("TapPilot");
        name.setTextSize(32);
        name.setTextColor(Ui.WHITE);
        name.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 24));
        root.addView(name, -2, -2);
        root.addView(new ProgressBar(this), -2, -2);
        setContentView(root);
    }

    @Override protected void onResume() { super.onResume(); handler.postDelayed(open, 1200); }
    @Override protected void onPause() { super.onPause(); handler.removeCallbacks(open); }
}
