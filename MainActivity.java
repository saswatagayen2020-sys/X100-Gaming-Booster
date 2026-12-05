package com.x100gamingbooster;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;
import android.view.Display;
import android.os.Build;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(15,15,18), PANEL = Color.rgb(32,25,29), RED = Color.rgb(255,55,65);
    private LinearLayout root;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences("profile", MODE_PRIVATE);
        buildHome();
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(0, 5, 0, 5);
        return t;
    }
    private void addCard(String heading) {
        TextView t = text(heading, 17, Color.WHITE, true);
        t.setBackgroundColor(PANEL); t.setPadding(16, 14, 16, 14);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 10, 0, 5); root.addView(t, p);
    }
    private void buildHome() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(1); root.setPadding(18, 22, 18, 24); root.setBackgroundColor(BG);
        scroll.addView(root); setContentView(scroll);

        TextView brand = text("X100 GAMING\\nBOOSTER", 29, RED, true);
        root.addView(brand);
        root.addView(text("PREMIUM PERFORMANCE EDITION  •  v1.0", 11, Color.LTGRAY, true));
        addCard("DEVICE PROFILE");
        root.addView(text("vivo X100  |  Dimensity 9300", 16, Color.WHITE, true));
        root.addView(text("Refresh rates reported by Android:", 13, Color.LTGRAY, false));
        root.addView(text(getRefreshRates(), 14, RED, true));

        addCard("FPS TARGET");
        Spinner fps = new Spinner(this);
        String[] fpsOptions = {"Maximum supported", "120 FPS target", "90 FPS target", "60 FPS target"};
        fps.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, fpsOptions));
        root.addView(fps);
        fps.setSelection(prefs.getInt("fps", 0));

        addCard("SENSITIVITY PROFILE  (0–200)");
        addSeek("General", "general", 152);
        addSeek("Red Dot", "red", 152);
        addSeek("2X Scope", "scope2", 85);
        addSeek("4X Scope", "scope4", 80);
        addSeek("DPI reference (300–600)", "dpi", 450, 300, 600);

        addCard("PERFORMANCE PROFILE");
        Spinner mode = new Spinner(this);
        String[] modes = {"Performance", "Balanced", "Battery Saver"};
        mode.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, modes));
        root.addView(mode);
        mode.setSelection(prefs.getInt("mode", 0));

        addCard("AIM TRAINING");
        root.addView(text("Practice crosshair placement and target tapping. This does not inject input into Free Fire or alter its built-in Aim Assist.", 13, Color.LTGRAY, false));
        Button practice = button("OPEN AIM PRACTICE");
        practice.setOnClickListener(v -> buildPractice());
        root.addView(practice);

        Button save = button("SAVE GAMING PROFILE");
        save.setOnClickListener(v -> {
            prefs.edit().putInt("fps", fps.getSelectedItemPosition()).putInt("mode", mode.getSelectedItemPosition()).apply();
            Toast.makeText(this, "Profile saved on this device", Toast.LENGTH_SHORT).show();
        });
        root.addView(save);
        root.addView(text("Note: This app provides profiles, device information and practice tools. Android/game FPS and touch settings remain controlled by the system and Free Fire.", 11, Color.GRAY, false));
    }

    private String getRefreshRates() {
        try {
            Display d = getWindowManager().getDefaultDisplay();
            if (Build.VERSION.SDK_INT >= 23) {
                Display.Mode[] modes = d.getSupportedModes();
                java.util.TreeSet<Integer> rates = new java.util.TreeSet<>();
                for (Display.Mode m : modes) rates.add(Math.round(m.getRefreshRate()));
                return rates.toString() + " Hz (display modes; game FPS may differ)";
            }
            return String.format(Locale.US, "%.0f Hz current display", d.getRefreshRate());
        } catch (Exception e) { return "Could not read display modes"; }
    }

    private void addSeek(String label, String key, int def) { addSeek(label, key, def, 0, 200); }
    private void addSeek(String label, String key, int def, int min, int max) {
        TextView title = text(label + ": " + prefs.getInt(key, def), 14, Color.WHITE, true);
        root.addView(title);
        SeekBar bar = new SeekBar(this); bar.setMax(max-min); bar.setProgress(prefs.getInt(key, def)-min);
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(RED));
        bar.setThumbTintList(android.content.res.ColorStateList.valueOf(RED));
        root.addView(bar);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean user) { title.setText(label + ": " + (p+min)); }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) { prefs.edit().putInt(key, b.getProgress()+min).apply(); }
        });
    }

    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.WHITE); b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(RED));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, 12, 0, 5); b.setLayoutParams(p);
        return b;
    }

    private void buildPractice() {
        root.removeAllViews();
        TextView heading = text("AIM PRACTICE", 25, RED, true); root.addView(heading);
        root.addView(text("Tap the red target as it appears. This is a standalone training exercise.", 14, Color.WHITE, false));
        FrameLayout arena = new FrameLayout(this); arena.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, 0, 1); ap.setMargins(0, 16, 0, 16); root.addView(arena, ap);
        TextView target = new TextView(this); target.setText("●"); target.setTextSize(44); target.setTextColor(RED); target.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(90, 90, Gravity.CENTER); arena.addView(target, tp);
        TextView score = text("Score: 0", 18, Color.WHITE, true); root.addView(score);
        final int[] points = {0};
        target.setOnClickListener(v -> {
            points[0]++; score.setText("Score: " + points[0]);
            int w = Math.max(100, arena.getWidth()-100), h = Math.max(100, arena.getHeight()-100);
            FrameLayout.LayoutParams np = (FrameLayout.LayoutParams) target.getLayoutParams();
            np.gravity = Gravity.TOP | Gravity.LEFT;
            np.leftMargin = (int)(Math.random()*w); np.topMargin = (int)(Math.random()*h);
            target.setLayoutParams(np);
        });
        Button back = button("BACK TO DASHBOARD"); back.setOnClickListener(v -> buildHome()); root.addView(back);
    }
}
