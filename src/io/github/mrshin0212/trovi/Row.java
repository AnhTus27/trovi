package io.github.mrshin0212.trovi;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import io.github.mrshin0212.trovi.core.VoiceSetup.Mark;

/** Một dòng bấm được: hình, tên, và ở cuối là nhãn tình trạng, công tắc hoặc mũi tên. */
final class Row {
    private final Activity activity;
    private final View view, press, next;
    private final TextView label, hint, chip;
    private final Switch toggle;
    private final ImageView icon;

    Row(Activity a, ViewGroup into, int image, String text, Runnable action) {
        activity = a;
        view = a.getLayoutInflater().inflate(R.layout.row, into, false);
        into.addView(view);
        press = view.findViewById(R.id.row_press);
        next = view.findViewById(R.id.row_next);
        label = view.findViewById(R.id.row_label);
        hint = view.findViewById(R.id.row_hint);
        chip = view.findViewById(R.id.row_chip);
        toggle = view.findViewById(R.id.row_switch);
        icon = view.findViewById(R.id.row_icon);
        icon.setImageResource(image);
        label.setText(text);
        press.setOnClickListener(v -> action.run());
        press.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                boolean sliding = toggle.getVisibility() == View.VISIBLE;
                info.setClassName((sliding ? Switch.class : Button.class).getName());
                info.setCheckable(sliding);
                info.setChecked(sliding && toggle.isChecked());
            }
        });
    }

    Row label(String text) {
        label.setText(text);
        return this;
    }

    /** Dòng đổi hẳn cách app làm việc: chữ và hình màu tím hồng. */
    Row accent() {
        label.setTextColor(activity.getColor(R.color.action));
        icon.setImageTintList(ColorStateList.valueOf(activity.getColor(R.color.action)));
        return this;
    }

    Row visible(boolean visible) {
        view.setVisibility(visible ? View.VISIBLE : View.GONE);
        return this;
    }

    /** Câu nhỏ dưới tên; null là không có. */
    Row hint(String text) {
        hint.setText(text);
        hint.setVisibility(text == null ? View.GONE : View.VISIBLE);
        return this;
    }

    Row mark(Mark mark) {
        if (mark == Mark.YES) return chip(mark.label, R.drawable.ic_yes, R.color.yes_bg, R.color.yes_text);
        if (mark == Mark.UNKNOWN) return chip(mark.label, R.drawable.ic_unknown, R.color.unknown_bg, R.color.unknown_text);
        return chip(mark.label, R.drawable.ic_no, R.color.no_bg, R.color.no_text);
    }

    /** Vừa làm xong việc của dòng này. */
    Row done(String text) {
        return chip(text, R.drawable.ic_yes, R.color.yes_bg, R.color.yes_text);
    }

    Row noChip() {
        chip.setVisibility(View.GONE);
        return this;
    }

    private Row chip(String text, int icon, int background, int color) {
        chip.setText(text);
        chip.setTextColor(activity.getColor(color));
        chip.setBackgroundTintList(ColorStateList.valueOf(activity.getColor(background)));
        chip.setCompoundDrawablesRelative(Sheet.icon(activity, icon, 14), null, null, null);
        chip.setVisibility(View.VISIBLE);
        return this;
    }

    Row on(boolean on) {
        toggle.setChecked(on);
        toggle.setVisibility(View.VISIBLE);
        next.setVisibility(View.GONE);
        return this;
    }
}
