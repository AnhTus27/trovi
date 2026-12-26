package io.github.mrshin0212.trovi;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import io.github.mrshin0212.trovi.core.Advice;
import io.github.mrshin0212.trovi.core.Assistant;
import io.github.mrshin0212.trovi.core.VoiceSetup.Tone;
import java.util.List;

/** Màn hình "Kiểm tra": nói đang sai ở đâu và có nút sửa. Tự hiện khi bấm icon mà gọi không được. */
public class CheckActivity extends Screen {
    private Row way, gemini, copy;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        build(R.string.check);
        Card call = card("goi", R.drawable.ic_mic, "Gọi Gemini");
        call.row(R.drawable.ic_mic, "Gọi thử", this::callGemini);
        way = call.row(R.drawable.ic_swap, "Đổi cách gọi", this::changeCall);
        Card google = card("google", R.drawable.ic_sparkles, "Google và Gemini");
        google.row(R.drawable.ic_search, "Quyền của app Google", () -> openFirst(null, appInfo(Assistant.GOOGLE_PKG), new Intent(Settings.ACTION_SETTINGS)));
        google.row(R.drawable.ic_bubble, "Chọn trợ lý mặc định", () -> openFirst(null,
                new Intent(Settings.ACTION_VOICE_INPUT_SETTINGS), new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
                new Intent(Settings.ACTION_SETTINGS)));
        gemini = google.row(R.drawable.ic_sparkle, "Mở app Gemini", this::openGemini);
        Card other = card("xem_them", R.drawable.ic_gear, "Xem thêm");
        other.row(R.drawable.ic_wave, getString(R.string.voice), () -> startActivity(new Intent(this, VoiceActivity.class)));
        other.row(R.drawable.ic_list, "Nhật ký", this::openLog);
        copy = other.row(R.drawable.ic_copy, "Sao chép chẩn đoán", () -> copyReport(copy));
        for (Card c : new Card[] {call, google, other}) c.tidy();
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<String> advice = Device.advice(this);
        boolean good = advice.get(0).equals(Advice.FINE);
        // Câu đầu của lời khuyên nói sai ở đâu, lên làm tên (bỏ dấu chấm); phần sau chỉ cách sửa.
        String first = advice.get(0);
        int end = (first + " ").indexOf(". ");
        StringBuilder rest = new StringBuilder(first.substring(end + 1).trim());
        for (String more : advice.subList(1, advice.size())) rest.append(rest.length() > 0 ? "\n\n" : "").append(more);
        banner.show(good ? Tone.GOOD : Tone.TODO, good ? "Ổn" : "Cần sửa", "", first.substring(0, end), rest.toString());
        banner.button("", null);
        banner.orb(BannerArt.Orb.NONE, null);
        way.hint("Dùng khi Gemini hiện ra mà micro không tự bật.");
        gemini.hint(null);
        copy.noChip();
    }

    private void changeCall() {
        way.hint("Đang dùng cách " + Device.nextCallType(this).describe() + ". Bấm Gọi thử xem micro có tự bật không.");
    }

    private void openGemini() {
        Intent app = Device.geminiApp(this);
        if (app == null) gemini.hint("Chưa cài app Gemini.");
        else startActivity(app);
    }
}
