package io.github.mrshin0212.trovi;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import io.github.mrshin0212.trovi.core.VoiceSetup.Tone;

/** Ô lớn đầu trang: nhãn tình trạng, câu chính, lời giải thích, nút cho việc cần làm ngay, và quả cầu micro. */
final class Banner {
    private final TextView pill, label, title, detail, button;
    private final View head, orb;
    private final BannerArt art;
    private final float dp;
    private BannerArt.Orb place;

    Banner(Activity a, ViewGroup into) {
        View all = a.getLayoutInflater().inflate(R.layout.banner, into, false), box = all.findViewById(R.id.banner);
        into.addView(all);
        dp = a.getResources().getDisplayMetrics().density;
        all.setBackground(BannerArt.dusk(a));
        box.setBackground(art = new BannerArt(a));
        box.setClipToOutline(true);
        head = all.findViewById(R.id.banner_head);
        pill = all.findViewById(R.id.banner_pill);
        label = all.findViewById(R.id.banner_label);
        title = all.findViewById(R.id.banner_title);
        detail = all.findViewById(R.id.banner_detail);
        button = all.findViewById(R.id.banner_button);
        orb = all.findViewById(R.id.orb);
        title.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> art.textEnd(textEnd()));
    }

    /** Mép phải của phần chữ, tính từ mép trái của ô. */
    private float textEnd() {
        return ((View) head.getParent()).getPaddingLeft() + Math.max(pill.getRight(), Math.max(label.getRight(), title.getRight()));
    }

    /** Chuỗi rỗng là không có phần đó. */
    void show(Tone tone, String pill, String label, String title, String detail) {
        put(this.pill, pill);
        put(this.label, label);
        put(this.title, title);
        put(this.detail, detail);
        // Không có dòng nhỏ ở giữa thì câu chính phải tự cách nhãn ra.
        margins(this.title, label.isEmpty() ? 9 : 0, -1);
        this.title.setTextSize(TypedValue.COMPLEX_UNIT_SP, tone == Tone.GOOD ? 22 : 19);
        this.pill.setBackgroundTintList(ColorStateList.valueOf(tone == Tone.GOOD ? 0xFF295B5B : tone == Tone.TODO ? 0xFF6A4A4E : 0xFF3F3A7E));
        this.pill.setCompoundDrawableTintList(ColorStateList.valueOf(tone == Tone.GOOD ? 0xFF79FBAE : tone == Tone.TODO ? 0xFFFFC46B : 0xFFB9B4D6));
    }

    /** Chừa phía trên và phía cuối dòng (dp); số âm là để nguyên. */
    private void margins(View v, float top, float end) {
        ViewGroup.MarginLayoutParams at = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
        int newTop = top < 0 ? at.topMargin : Math.round(top * dp), newEnd = end < 0 ? at.getMarginEnd() : Math.round(end * dp);
        if (newTop == at.topMargin && newEnd == at.getMarginEnd()) return;
        at.topMargin = newTop;
        at.setMarginEnd(newEnd);
        v.setLayoutParams(at);
    }

    private static void put(TextView at, String text) {
        if (!text.contentEquals(at.getText())) at.setText(text);
        at.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
    }

    void button(String text, Runnable action) {
        put(button, text);
        button.setOnClickListener(v -> action.run());
    }

    /** @param call việc khi bấm vào quả cầu, null là không bấm được */
    void orb(BannerArt.Orb orb, Runnable call) {
        this.orb.setVisibility(call == null ? View.GONE : View.VISIBLE);
        this.orb.setOnClickListener(call == null ? null : v -> call.run());
        if (orb == place) return;
        boolean first = place == null;
        place = orb;
        art.orb(orb);
        FrameLayout.LayoutParams at = (FrameLayout.LayoutParams) this.orb.getLayoutParams();
        at.topMargin = Math.round(BannerArt.TOP * dp) - at.height / 2;
        at.setMarginEnd(Math.round(BannerArt.fromRight(orb) * dp) - at.width / 2);
        this.orb.setLayoutParams(at);
        // Chữ không được đè lên quả cầu: ở giữa thì lời giải thích nằm dưới nó, nép bên phải thì mọi chữ nằm bên trái nó.
        float taken = orb == BannerArt.Orb.NONE ? 0 : BannerArt.fromRight(orb) + BannerArt.RADIUS + (orb == BannerArt.Orb.WIDE ? 38 : 10) - 16;
        margins(head, -1, taken);
        margins(detail, -1, orb == BannerArt.Orb.SIDE ? taken : 0);
        head.setMinimumHeight(orb == BannerArt.Orb.WIDE ? Math.round(89 * dp) : 0);
        if (orb != BannerArt.Orb.WIDE) return;
        // Vừa chuyển sang chạy được thì vạch âm thanh mọc lên một lần cho thấy; mở màn hình ra đã chạy sẵn thì đứng yên.
        if (first || !ValueAnimator.areAnimatorsEnabled()) {
            art.sound(1);
            return;
        }
        ValueAnimator rise = ValueAnimator.ofFloat(0, 1).setDuration(600);
        rise.addUpdateListener(v -> art.sound((float) v.getAnimatedValue()));
        rise.start();
    }
}
