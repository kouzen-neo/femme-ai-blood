package io.github.kouzen.femme;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.IOException;
import java.util.Locale;

/** What the first start shows while there is no model. */
final class FirstStart extends LinearLayout {
    private static final int TEXT = 0xffece8ee, MUTED = 0xff9a92a0, ACCENT = 0xffe0869c, BACK = 0xff17151a, FIELD = 0xff242128;
    private final Activity activity;
    private final Runnable ready;
    private final TextView about;
    private final Button button;
    private final long size;
    private Model model; // the download at work

    FirstStart(Activity activity, Runnable ready) {
        super(activity);
        this.activity = activity;
        this.ready = ready;
        size = Long.parseLong(activity.getString(R.string.model_bytes));
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setBackgroundColor(BACK);
        int edge = points(24);
        setOnApplyWindowInsetsListener((v, all) -> {
            setPadding(edge, edge + all.getSystemWindowInsetTop(), edge, edge + all.getSystemWindowInsetBottom());
            return all;
        });
        setPadding(edge, edge, edge, edge);
        add(line("Femme needs her model", 20, TEXT), 0);
        about = line("It is downloaded once, " + megabytes(size) + " MB.", 15, MUTED);
        add(about, 8);
        button = new Button(activity);
        button.setAllCaps(false);
        button.setStateListAnimator(null);
        button.setOnClickListener(v -> { if (model == null) start(); else stop(); });
        add(button, 20);
        dress("Download", true);
    }

    private void start() {
        Model now = new Model(activity.getString(R.string.model_url), activity.getString(R.string.model_sha256), size, activity.getFilesDir());
        model = now;
        dress("Cancel", false);
        follow();
        new Thread(() -> {
            String trouble = null;
            try {
                now.fetch();
            } catch (IOException | RuntimeException e) {
                android.util.Log.w("femme", "no model", e);
                trouble = "The download broke off. Try again to go on from there.";
            }
            String how = trouble;
            post(() -> end(now, how));
        }, "model").start();
    }

    private void end(Model which, String trouble) {
        if (model != which || activity.isDestroyed()) return;
        model = null;
        if (trouble == null) {
            ready.run();
            return;
        }
        about.setText(trouble);
        dress("Download", true);
    }

    void stop() {
        if (model == null) return;
        // the thread ends by itself and finds nobody waiting
        model.stop();
        model = null;
        about.setText("Stopped. The next download goes on from there.");
        dress("Download", true);
    }

    private void follow() {
        if (model == null) return;
        about.setText("Downloading: " + megabytes(model.got()) + " of " + megabytes(size) + " MB");
        postDelayed(this::follow, 200);
    }

    private void dress(String name, boolean main) {
        button.setText(name);
        button.setTextColor(main ? BACK : TEXT);
        GradientDrawable plate = new GradientDrawable();
        plate.setColor(ColorStateList.valueOf(main ? ACCENT : FIELD));
        plate.setCornerRadius(points(8));
        button.setBackground(plate);
    }

    private TextView line(String text, int size, int color) {
        TextView t = new TextView(activity);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private void add(View v, int above) {
        LayoutParams at = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        at.topMargin = points(above);
        addView(v, at);
    }

    private int points(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    private static String megabytes(long bytes) { return String.format(Locale.ROOT, "%.1f", bytes / 1e6); }
}
