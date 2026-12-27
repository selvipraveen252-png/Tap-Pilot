package com.tappilot;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;

public class AutoService extends AccessibilityService {
    static AutoService instance;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ArrayList<TextView> targets = new ArrayList<>();
    private WindowManager wm;
    private LinearLayout panel;
    private TextView play, speed, timer;
    private int minutes = 5;
    private boolean small;
    private static final String[] MARKS = {"", " H", " ↑", " →"};
    private boolean running;
    private int interval = 500, next;

    private final Runnable autoStop = this::stop;
    private final Runnable tick = this::tap;

    @Override
    protected void onServiceConnected() {
        instance = this;
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        interval = getSharedPreferences("s", 0).getInt("interval", 500);
        minutes = getSharedPreferences("s", 0).getInt("minutes", 5);
        show();
    }

    void show() {
        if (panel != null) return;
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(Ui.box(Ui.ROAD, Ui.dp(this, 20)));
        int p = Ui.dp(this, 6);
        panel.setPadding(p, p, p, p);

        TextView handle = item("≡", null);
        play = item("▶", () -> { if (running) stop(); else start(); });
        item("+", this::addTarget);
        item("−", this::removeTarget);
        item("Fast", () -> setSpeed(interval - 100));
        speed = item("", null);
        item("Slow", () -> setSpeed(interval + 100));
        timer = item(minutes + "\nmin", this::nextTimer);
        item("▴▾", this::toggleSize);
        item("✕", this::hide);
        setSpeed(interval);

        WindowManager.LayoutParams lp = params();
        lp.x = 0;
        lp.y = Ui.dp(this, 120);
        drag(handle, panel, lp, null);
        wm.addView(panel, lp);
        String saved = getSharedPreferences("s", 0).getString("layout", "");
        for (String row : saved.split(";")) {
            String[] a = row.split(",");
            if (a.length == 3) addTarget(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        }
        if (targets.isEmpty()) addTarget();
    }

    private TextView item(String label, Runnable action) {
        TextView t = Ui.button(this, label, 0x00000000, Ui.WHITE);
        if (action != null) t.setOnClickListener(v -> action.run());
        t.setMinHeight(Ui.dp(this, 40));
        panel.addView(t);
        return t;
    }

    private WindowManager.LayoutParams params() {
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-2, -2,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.LEFT;
        return lp;
    }

    private void drag(View handle, View window, WindowManager.LayoutParams lp, Runnable click) {
        float[] s = new float[5];
        handle.setOnTouchListener((v, e) -> {
            float dx = e.getRawX() - s[0], dy = e.getRawY() - s[1];
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                s[0] = e.getRawX(); s[1] = e.getRawY(); s[2] = lp.x; s[3] = lp.y; s[4] = 0;
            } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                if (Math.hypot(dx, dy) > Ui.dp(this, 8)) s[4] = 1;
                if (s[4] == 1) {
                    lp.x = (int) (s[2] + dx);
                    lp.y = (int) (s[3] + dy);
                    wm.updateViewLayout(window, lp);
                }
            } else if (e.getAction() == MotionEvent.ACTION_UP) {
                if (s[4] == 0 && click != null) click.run();
                else save();
            }
            return true;
        });
    }

    private void addTarget() {
        if (running || targets.size() >= 5) return;
        addTarget(Ui.dp(this, 160), Ui.dp(this, 300 + 64 * targets.size()), 0);
        save();
    }

    private void addTarget(int x, int y, int type) {
        int size = Ui.dp(this, 56);
        TextView t = Ui.button(this, "", 0, 0xFF181B22);
        t.setBackground(Ui.box(0xAAFFC400, size / 2));
        t.setTag(type);
        t.setText((targets.size() + 1) + MARKS[type]);
        WindowManager.LayoutParams lp = params();
        lp.width = size;
        lp.height = size;
        lp.x = x;
        lp.y = y;
        int number = targets.size() + 1;
        drag(t, t, lp, () -> {
            int next = ((int) t.getTag() + 1) % MARKS.length;
            t.setTag(next);
            t.setText(number + MARKS[next]);
            save();
        });
        wm.addView(t, lp);
        targets.add(t);
    }

    private void removeTarget() {
        if (running || targets.isEmpty()) return;
        wm.removeView(targets.remove(targets.size() - 1));
        save();
    }

    private void save() {
        StringBuilder b = new StringBuilder();
        for (TextView t : targets) {
            WindowManager.LayoutParams lp = (WindowManager.LayoutParams) t.getLayoutParams();
            b.append(lp.x).append(',').append(lp.y).append(',').append(t.getTag()).append(';');
        }
        getSharedPreferences("s", 0).edit().putString("layout", b.toString()).apply();
    }

    private void nextTimer() {
        if (running) return;
        minutes = minutes == 5 ? 10 : minutes == 10 ? 30 : 5;
        timer.setText(minutes + "\nmin");
        getSharedPreferences("s", 0).edit().putInt("minutes", minutes).apply();
    }

    private void toggleSize() {
        small = !small;
        for (int i = 2; i < panel.getChildCount(); i++) {
            View v = panel.getChildAt(i);
            if (!"▴▾".contentEquals(((TextView) v).getText())) v.setVisibility(small ? View.GONE : View.VISIBLE);
        }
    }

    private void setSpeed(int ms) {
        interval = Math.max(100, Math.min(5000, ms));
        speed.setText(interval + "\nms");
        getSharedPreferences("s", 0).edit().putInt("interval", interval).apply();
    }

    // While running, targets let touches pass through to the app below
    private void passThrough(boolean on) {
        for (TextView t : targets) {
            WindowManager.LayoutParams lp = (WindowManager.LayoutParams) t.getLayoutParams();
            if (on) lp.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            else lp.flags &= ~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            wm.updateViewLayout(t, lp);
        }
    }

    private void start() {
        if (targets.isEmpty()) return;
        running = true;
        next = 0;
        play.setText("■");
        play.setBackground(Ui.box(Ui.RED, Ui.dp(this, 14)));
        passThrough(true);
        handler.postDelayed(tick, 300);
        handler.postDelayed(autoStop, minutes * 60_000L);
    }

    private void stop() {
        running = false;
        handler.removeCallbacks(tick);
        handler.removeCallbacks(autoStop);
        if (panel == null) return;
        play.setText("▶");
        play.setBackground(null);
        passThrough(false);
    }

    private void tap() {
        if (!running) return;
        View t = targets.get(next++ % targets.size());
        int[] xy = new int[2];
        t.getLocationOnScreen(xy);
        float x = xy[0] + t.getWidth() / 2f, y = xy[1] + t.getHeight() / 2f;
        int type = (int) t.getTag();
        Path path = new Path();
        path.moveTo(x, y);
        if (type == 2) path.lineTo(x, Math.max(0, y - Ui.dp(this, 220)));
        if (type == 3) path.lineTo(x + Ui.dp(this, 220), y);
        int length = type == 0 ? 40 : type == 1 ? 600 : 300;
        dispatchGesture(new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, length))
                .build(), null, null);
        handler.postDelayed(tick, length + interval);
    }

    private void hide() {
        stop();
        for (TextView t : targets) wm.removeView(t);
        targets.clear();
        small = false;
        if (panel != null) wm.removeView(panel);
        panel = null;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() { stop(); }

    @Override
    public void onDestroy() {
        hide();
        instance = null;
        super.onDestroy();
    }
}
