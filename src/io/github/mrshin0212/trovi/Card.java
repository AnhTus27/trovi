package io.github.mrshin0212.trovi;

import android.app.Activity;
import android.content.SharedPreferences;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

/** Một thẻ gập được, bên trong là các dòng bấm được. Gập hay mở thì nhớ cho lần sau. */
final class Card {
    private static final String FOLDED = "gap_";

    final View view;
    private final Activity activity;
    private final ViewGroup body;
    private final View head, fold;
    private final String key;
    private boolean open;

    Card(Activity a, ViewGroup into, String key, int icon, String title) {
        activity = a;
        this.key = FOLDED + key;
        view = a.getLayoutInflater().inflate(R.layout.card, into, false);
        into.addView(view);
        body = view.findViewById(R.id.card_body);
        head = view.findViewById(R.id.card_head);
        fold = view.findViewById(R.id.card_fold);
        ((ImageView) view.findViewById(R.id.card_icon)).setImageResource(icon);
        ((TextView) view.findViewById(R.id.card_title)).setText(title);
        head.setAccessibilityHeading(true);
        head.setOnClickListener(v -> {
            TransitionManager.beginDelayedTransition(into, new AutoTransition().setDuration(160));
            open(!open);
            SharedPreferences.Editor saved = Device.prefs(a).edit();
            (open ? saved.remove(this.key) : saved.putBoolean(this.key, true)).apply();
        });
        open(!Device.prefs(a).getBoolean(this.key, false));
    }

    void open(boolean open) {
        this.open = open;
        body.setVisibility(open ? View.VISIBLE : View.GONE);
        fold.setRotation(open ? 0 : 180);
        head.setStateDescription(open ? "đang mở" : "đang gập");
    }

    Row row(int icon, String label, Runnable action) {
        return new Row(activity, body, icon, label, action);
    }

    /** Sau khi vài dòng hiện ra hay ẩn đi: dòng trên cùng không có vạch ngăn, không còn dòng nào thì ẩn cả thẻ. */
    void tidy() {
        boolean any = false;
        for (int i = 0; i < body.getChildCount(); i++) {
            View row = body.getChildAt(i);
            if (row.getVisibility() != View.VISIBLE) continue;
            row.findViewById(R.id.row_line).setVisibility(any ? View.VISIBLE : View.INVISIBLE);
            any = true;
        }
        view.setVisibility(any ? View.VISIBLE : View.GONE);
    }
}
