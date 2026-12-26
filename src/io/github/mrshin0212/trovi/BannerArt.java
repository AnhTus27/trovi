package io.github.mrshin0212.trovi;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;

/**
 * Nền của ô lớn đầu trang: nền tím, hai đường sóng, quả cầu micro và các vạch âm thanh hai bên. Vạch
 * âm thanh cao lên là app đang chạy; còn thiếu bước thì không có vạch, quả cầu nép sang phải nhường chỗ cho chữ.
 */
final class BannerArt extends Drawable {
    /** Quả cầu: ở giữa hai dải vạch, nép bên phải, hay không vẽ. */
    enum Orb { WIDE, SIDE, NONE }

    /** Các số đo tính bằng dp. */
    static final float RADIUS = 29, TOP = 60;
    /** TALL là chiều cao của ô khi chỉ có nhãn, câu gọi và quả cầu. */
    private static final float CORNER = 14, TALL = 118;
    /** Vị trí so với tâm quả cầu và chiều cao của từng vạch (đơn vị: phần của bán kính quả cầu). */
    private static final float[][] BARS = {
            {-2.92f, .14f}, {-2.73f, .30f}, {-2.55f, .14f}, {-2.38f, .32f}, {-2.14f, .52f}, {-1.93f, .92f}, {-1.74f, .53f}, {-1.51f, .34f},
            {-1.35f, .18f}, {-1.21f, .13f}, {1.21f, .11f}, {1.35f, .16f}, {1.51f, .34f}, {1.74f, .54f}, {1.95f, .92f}, {2.15f, .52f},
            {2.37f, .33f}, {2.52f, .14f}, {2.68f, .26f}, {2.86f, .08f}};

    private final float dp;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Orb orb = Orb.NONE;
    /** 0 là vạch âm thanh nằm bẹp, 1 là cao đủ. */
    private float sound;
    /** Chữ bên trái kéo dài tới đâu: vạch nào nằm dưới chữ thì thôi, khỏi rối mắt. */
    private float textEnd;

    BannerArt(Context c) {
        dp = c.getResources().getDisplayMetrics().density;
    }

    /** Phần trời tối phía sau ô lớn, chuyển dần sang nền sáng của trang ở mép dưới. */
    static Drawable dusk(Context c) {
        GradientDrawable d = new GradientDrawable();
        d.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
        d.setColors(new int[] {c.getColor(R.color.dusk_1), c.getColor(R.color.dusk_2), c.getColor(R.color.dusk_3), c.getColor(R.color.dusk_4),
                c.getColor(R.color.dusk_5), c.getColor(R.color.page_top)}, new float[] {0, .25f, .6f, .86f, .94f, 1});
        return d;
    }

    /** Tâm quả cầu cách mép phải bao nhiêu dp. */
    static float fromRight(Orb orb) {
        return orb == Orb.WIDE ? 94 : 49;
    }

    void orb(Orb orb) {
        this.orb = orb;
        invalidateSelf();
    }

    void sound(float level) {
        sound = level;
        invalidateSelf();
    }

    void textEnd(float px) {
        if (px == textEnd) return;
        textEnd = px;
        invalidateSelf();
    }

    @Override
    public void draw(Canvas c) {
        Rect b = getBounds();
        float w = b.width(), h = b.height();
        c.save();
        c.translate(b.left, b.top);
        sky(c, w, h);
        waves(c, w, h);
        if (orb != Orb.NONE) {
            float x = w - fromRight(orb) * dp, y = TOP * dp, r = RADIUS * dp;
            if (orb == Orb.WIDE) bars(c, x, y, r);
            orb(c, x, y, r);
        }
        c.restore();
    }

    private void sky(Canvas c, float w, float h) {
        paint.setStyle(Paint.Style.FILL);
        shade(c, w, h, new LinearGradient(0, 0, w, 0, new int[] {0xFF1B1960, 0xFF221C74, 0xFF36209A, 0xFF4A22BC}, new float[] {0, .42f, .74f, 1},
                Shader.TileMode.CLAMP));
        shade(c, w, h, new LinearGradient(0, h * .3f, 0, h, 0x005840CC, 0x995840CC, Shader.TileMode.CLAMP));
        shade(c, w, h, new RadialGradient(w, h * .3f, 120 * dp, 0x99722FE6, 0x00722FE6, Shader.TileMode.CLAMP));
        // Mảng sáng hơn ở góc trên bên phải.
        float k = TALL * dp;
        Path corner = new Path();
        corner.moveTo(w * .84f, 0);
        corner.cubicTo(w * .81f, k * .12f, w * .76f, k * .22f, w * .66f, k * .30f);
        corner.lineTo(w, k * .62f);
        corner.lineTo(w, 0);
        corner.close();
        paint.setShader(new LinearGradient(w * .70f, k * .5f, w * .92f, 0, 0x008A4CF0, 0x298A4CF0, Shader.TileMode.CLAMP));
        c.drawPath(corner, paint);
        paint.setShader(null);
    }

    private void shade(Canvas c, float w, float h, Shader shader) {
        paint.setShader(shader);
        c.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
    }

    private void waves(Canvas c, float w, float h) {
        // Đo theo ô thấp nhất và bám mép dưới, nên ô có cao thêm thì sóng vẫn nằm ở dưới cùng.
        float k = TALL * dp, top = h - k;
        Path left = new Path();
        left.moveTo(w * .27f, top + k * .94f);
        left.cubicTo(w * .34f, top + k * .80f, w * .39f, top + k * .72f, w * .45f, top + k * .72f);
        left.cubicTo(w * .55f, top + k * .72f, w * .64f, top + k * .95f, w * .80f, top + k);
        Path right = new Path();
        right.moveTo(w * .64f, h);
        right.cubicTo(w * .75f, top + k * .985f, w * .81f, top + k * .905f, w * .87f, top + k * .84f);
        right.cubicTo(w * .92f, top + k * .785f, w * .96f, top + k * .73f, w, top + k * .66f);
        Path ribbon = new Path();
        ribbon.moveTo(w * .78f, top + k * .945f);
        ribbon.cubicTo(w * .87f, top + k * .83f, w * .93f, top + k * .64f, w, top + k * .43f);
        ribbon.lineTo(w, top + k * .66f);
        ribbon.cubicTo(w * .96f, top + k * .73f, w * .92f, top + k * .785f, w * .87f, top + k * .84f);
        ribbon.close();
        under(c, right, w * .64f, w, h, top + k * .66f, 0x4D7A45F0);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(w * .78f, 0, w, 0, 0x00A05CF2, 0x52A05CF2, Shader.TileMode.CLAMP));
        c.drawPath(ribbon, paint);
        // Ô cao thêm là vì có lời giải thích ở dưới: bỏ con sóng bên trái cho dễ đọc.
        if (h < k * 1.1f) {
            under(c, left, w * .27f, w * .80f, h, top + k * .72f, 0x406E78FF);
            stroke(c, left, w * .27f, w * .80f, new int[] {0x005C82F5, 0xB35C82F5, 0x8C6F62EE, 0x006F62EE}, new float[] {0, .34f, .62f, 1});
        }
        stroke(c, right, w * .64f, w, new int[] {0x007F93FF, 0xCC7F93FF, 0xB3A45CF2, 0xD9B266F6}, new float[] {0, .45f, .66f, 1});
    }

    /** Phần bên dưới một đường sóng, nhạt dần xuống mép dưới. */
    private void under(Canvas c, Path line, float from, float to, float bottom, float top, int color) {
        Path area = new Path(line);
        area.lineTo(to, bottom);
        area.lineTo(from, bottom);
        area.close();
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(0, top, 0, bottom, color, color & 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawPath(area, paint);
        paint.setShader(null);
    }

    /** Đường sóng: một nét mảnh sáng trên một nét rộng mờ. */
    private void stroke(Canvas c, Path line, float from, float to, int[] colors, float[] at) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setShader(new LinearGradient(from, 0, to, 0, colors, at, Shader.TileMode.CLAMP));
        paint.setAlpha(60);
        paint.setStrokeWidth(3.5f * dp);
        c.drawPath(line, paint);
        paint.setAlpha(255);
        paint.setStrokeWidth(dp);
        c.drawPath(line, paint);
        paint.setShader(null);
    }

    private void bars(Canvas c, float x, float y, float r) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(2.1f * dp);
        for (float[] bar : BARS) {
            float at = x + bar[0] * r;
            if (at < textEnd + 5 * dp) continue;
            float half = bar[1] * sound * r / 2 - dp;
            paint.setColor(mix(0xFF6A48E4, 0xFFD09AF8, Math.min(1, bar[1] * 1.15f)));
            c.drawLine(at, y - Math.max(0, half), at, y + Math.max(0, half) + .01f, paint);
        }
    }

    private void orb(Canvas c, float x, float y, float r) {
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new RadialGradient(x, y, r * 1.5f, new int[] {0x4D8E7CF5, 0x4D8E7CF5, 0x008E7CF5}, new float[] {0, .64f, 1},
                Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r * 1.5f, paint);
        paint.setShader(new LinearGradient(0, y - r, 0, y + r, new int[] {0xFF8A69F4, 0xFF6D4AE4, 0xFF5334CC, 0xFF5238C8},
                new float[] {0, .32f, .62f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, paint);
        // Quả cầu thuỷ tinh: sáng dần ra mép, rồi một viền mảnh.
        paint.setShader(new RadialGradient(x, y, r, new int[] {0x009F96FA, 0x009F96FA, 0x4D9F96FA, 0xCCB4AAFB}, new float[] {0, .66f, .88f, 1},
                Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp);
        paint.setShader(new LinearGradient(0, y - r, 0, y + r, new int[] {0xFFD0C6FE, 0xB3A79CF7, 0xFFA3AAF8}, null, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r - .5f * dp, paint);
        paint.setShader(null);
        // Micro: thân, vòng đỡ và chân.
        paint.setColor(0xFFFFFFFF);
        paint.setStyle(Paint.Style.FILL);
        c.drawRoundRect(x - .17f * r, y - .47f * r, x + .17f * r, y + .2f * r, .17f * r, .17f * r, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(.078f * r);
        Path stand = new Path();
        stand.moveTo(x - .31f * r, y + .04f * r);
        stand.cubicTo(x - .31f * r, y + .46f * r, x + .31f * r, y + .46f * r, x + .31f * r, y + .04f * r);
        stand.moveTo(x, y + .36f * r);
        stand.lineTo(x, y + .5f * r);
        c.drawPath(stand, paint);
    }

    private static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int from = a >>> shift & 255, to = b >>> shift & 255;
            out |= Math.round(from + (to - from) * t) << shift;
        }
        return out;
    }

    @Override
    public void getOutline(Outline outline) {
        outline.setRoundRect(getBounds(), CORNER * dp);
    }

    @Override
    public void setAlpha(int alpha) { }

    @Override
    public void setColorFilter(ColorFilter filter) { }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
