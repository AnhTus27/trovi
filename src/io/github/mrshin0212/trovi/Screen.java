package io.github.mrshin0212.trovi;

import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Insets;
import android.net.Uri;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import io.github.mrshin0212.trovi.core.Brief;
import java.util.List;

/** Phần chung của hai màn hình "Gọi bằng giọng nói" và "Kiểm tra": khung trang, ô lớn, các thẻ, bảng nhật ký, và việc mở sang chỗ khác. */
abstract class Screen extends Activity {
    /** Màn hình rộng thì phần nội dung chỉ rộng tới đây (dp), nằm giữa. */
    private static final int WIDEST = 560;

    Banner banner;
    private LinearLayout cards;
    private Dialog sheet;

    void build(int title) {
        getWindow().setDecorFitsSystemWindows(false);
        setContentView(R.layout.page);
        ((TextView) findViewById(R.id.title)).setText(title);
        findViewById(R.id.back).setOnClickListener(v -> finish());
        View bar = findViewById(R.id.bar);
        LinearLayout column = findViewById(R.id.column);
        banner = new Banner(this, column);
        cards = new LinearLayout(this);
        cards.setOrientation(LinearLayout.VERTICAL);
        cards.setClipToPadding(false);
        column.addView(cards);
        int side = Math.max(dp(8), dp(getResources().getConfiguration().screenWidthDp - WIDEST) / 2);
        View dusk = column.getChildAt(0);
        // Trang trải ra sau thanh trạng thái và thanh điều hướng, chỉ chữ và nút là chừa chỗ.
        findViewById(R.id.page).setOnApplyWindowInsetsListener((v, insets) -> {
            Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            int left = Math.max(side, safe.left + dp(8)), right = Math.max(side, safe.right + dp(8));
            bar.setPadding(safe.left, safe.top, safe.right, 0);
            dusk.setPadding(left, dusk.getPaddingTop(), right, dusk.getPaddingBottom());
            cards.setPadding(left, 0, right, safe.bottom + dp(6));
            return WindowInsets.CONSUMED;
        });
    }

    /** Dấu ba chấm ở góc trên bên phải. */
    void menu(String[] names, Runnable... actions) {
        View more = findViewById(R.id.more);
        more.setVisibility(View.VISIBLE);
        more.setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v, Gravity.END);
            for (int i = 0; i < names.length; i++) menu.getMenu().add(0, i, i, names[i]);
            menu.setOnMenuItemClickListener(item -> {
                actions[item.getItemId()].run();
                return true;
            });
            menu.show();
        });
    }

    Card card(String key, int icon, String title) {
        return new Card(this, cards, key, icon, title);
    }

    void open(Sheet s) {
        if (sheet != null) sheet.dismiss();
        sheet = s.show();
    }

    @Override
    protected void onDestroy() {
        if (sheet != null) sheet.dismiss();
        super.onDestroy();
    }

    /** Mười lần gọi gần nhất, mỗi lần một dòng. */
    void openLog() {
        List<Brief> calls = Device.calls(this);
        Sheet s = new Sheet(this, "Nhật ký");
        s.text(calls.isEmpty() ? "Chưa gọi lần nào." : calls.size() + " lần gọi gần nhất. Dấu xanh là Gemini đã hiện.");
        float when = 0;
        for (Brief b : calls) {
            boolean good = b.end == Brief.End.GOOD;
            View line = s.line(good ? R.drawable.ic_yes : b.end == Brief.End.BAD ? R.drawable.ic_no : R.drawable.ic_unknown, b.when,
                    good ? b.how : b.how + ": " + b.result);
            line.findViewById(R.id.line_icon).setContentDescription(b.result);
            when = Math.max(when, ((TextView) line.findViewById(R.id.line_when)).getPaint().measureText(b.when));
        }
        // Cột giờ rộng bằng nhau thì các câu thẳng hàng.
        ViewGroup lines = s.body();
        for (int i = 1; i < lines.getChildCount(); i++) ((TextView) lines.getChildAt(i).findViewById(R.id.line_when)).setMinWidth((int) when + 1);
        open(s.button("Đóng", false, () -> { }));
    }

    /**
     * Mở màn hình đầu tiên mà máy có.
     *
     * @param hint sang đó rồi thì tìm mục nào, null là khỏi nhắc
     */
    void openFirst(String hint, Intent... screens) {
        for (Intent screen : screens) {
            try {
                startActivity(screen);
                if (hint != null) say(hint);
                return;
            } catch (ActivityNotFoundException | SecurityException e) {
                // Máy không có màn hình này thì thử màn hình kế tiếp.
            }
        }
        say("Máy không cho mở Cài đặt từ đây. Hãy tự mở Cài đặt.");
    }

    private void say(String text) {
        Toast.makeText(getApplicationContext(), text, Toast.LENGTH_LONG).show();
    }

    /** Trang "Thông tin ứng dụng" của một app. */
    static Intent appInfo(String pkg) {
        return new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", pkg, null));
    }

    /** Gọi Gemini như bấm icon, dù trợ lý mặc định trông không phải Google. */
    void callGemini() {
        startActivity(new Intent(this, AskActivity.class).putExtra(AskActivity.FORCE, true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    /** Chép chẩn đoán theo tình trạng lúc bấm, rồi báo ngay ở dòng vừa bấm. */
    void copyReport(Row pressed) {
        getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Trovi", Device.report(this)));
        pressed.done("Đã chép");
    }

    int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
