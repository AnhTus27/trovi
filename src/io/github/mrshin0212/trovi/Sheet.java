package io.github.mrshin0212.trovi;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Bảng trượt lên từ cạnh dưới màn hình. */
final class Sheet {
    /** Máy tính bảng hay màn hình ngang thì bảng cũng chỉ rộng tới đây (dp). */
    private static final int WIDEST = 480;

    private final Activity activity;
    private final Dialog dialog;
    private final ViewGroup body, buttons;

    Sheet(Activity a, String title) {
        activity = a;
        dialog = new Dialog(a, R.style.Sheet);
        View view = a.getLayoutInflater().inflate(R.layout.sheet, null);
        LinearLayout frame = new LinearLayout(a);
        frame.addView(view, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        int edge = Math.round(8 * a.getResources().getDisplayMetrics().density);
        frame.setPadding(edge, edge, edge, edge);
        dialog.setContentView(frame);
        dialog.setTitle(title);
        ((TextView) view.findViewById(R.id.sheet_title)).setText(title);
        body = view.findViewById(R.id.sheet_body);
        buttons = view.findViewById(R.id.sheet_buttons);
        buttons.setVisibility(View.GONE);
        Window w = dialog.getWindow();
        w.setGravity(Gravity.BOTTOM);
        boolean wide = a.getResources().getConfiguration().screenWidthDp > WIDEST;
        w.setLayout(wide ? Math.round(WIDEST * a.getResources().getDisplayMetrics().density) : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    Sheet text(String text) {
        View line = line(0, "", text);
        TextView t = line.findViewById(R.id.line_text);
        t.setTextColor(activity.getColor(R.color.ink_soft));
        t.setLineSpacing(0, 1.15f);
        ((ViewGroup.MarginLayoutParams) t.getLayoutParams()).setMarginStart(0);
        return this;
    }

    /**
     * Một dòng.
     *
     * @param icon 0 là không có hình
     * @param when chữ mờ ở đầu dòng (giờ, số thứ tự), rỗng là không có
     */
    View line(int icon, String when, String text) {
        View line = activity.getLayoutInflater().inflate(R.layout.sheet_line, body, false);
        ImageView at = line.findViewById(R.id.line_icon);
        if (icon == 0) at.setVisibility(View.GONE);
        else at.setImageResource(icon);
        TextView first = line.findViewById(R.id.line_when);
        first.setText(when);
        if (when.isEmpty()) first.setVisibility(View.GONE);
        else if (icon == 0) ((ViewGroup.MarginLayoutParams) first.getLayoutParams()).setMarginStart(0);
        ((TextView) line.findViewById(R.id.line_text)).setText(text);
        body.addView(line);
        return line;
    }

    /** Một lựa chọn: bấm là chọn và đóng bảng. */
    Sheet choice(String text, boolean chosen, Runnable action) {
        View line = line(chosen ? R.drawable.ic_chosen : R.drawable.ic_choice, "", text);
        line.setMinimumHeight(Math.round(46 * activity.getResources().getDisplayMetrics().density));
        line.setBackgroundResource(ripple());
        line.setSelected(chosen);
        line.setOnClickListener(v -> close(action));
        return this;
    }

    /** Nút ở cuối bảng; nút chính nền tím. */
    Sheet button(String text, boolean main, Runnable action) {
        TextView b = new TextView(activity, null, 0, R.style.Button);
        b.setText(text);
        b.setBackgroundResource(main ? R.drawable.button_violet : R.drawable.button_soft);
        b.setTextColor(main ? 0xFFFFFFFF : activity.getColor(R.color.violet));
        b.setOnClickListener(v -> close(action));
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        at.setMarginStart(Math.round(8 * activity.getResources().getDisplayMetrics().density));
        buttons.addView(b, at);
        buttons.setVisibility(View.VISIBLE);
        return this;
    }

    private void close(Runnable action) {
        dialog.dismiss();
        action.run();
    }

    ViewGroup body() {
        return body;
    }

    Dialog show() {
        dialog.show();
        return dialog;
    }

    private int ripple() {
        TypedValue v = new TypedValue();
        activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, v, true);
        return v.resourceId;
    }

    /** Biểu tượng cỡ cho sẵn (dp), để đặt cạnh chữ. */
    static Drawable icon(Activity a, int id, int size) {
        Drawable d = a.getDrawable(id);
        int px = Math.round(size * a.getResources().getDisplayMetrics().density);
        d.setBounds(0, 0, px, px);
        return d;
    }
}
