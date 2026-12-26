package io.github.mrshin0212.trovi.core;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Một lần gọi, nói gọn trong một dòng cho người dùng đọc. Dòng đầy đủ do Device.remember ghi, chỉ dành cho đoạn chẩn đoán. */
public final class Brief {
    public enum End { GOOD, BAD, UNSURE }

    private static final Pattern LINE = Pattern.compile("(\\d\\d/\\d\\d) (\\d\\d:\\d\\d):\\d\\d  (giọng nói( lúc khoá máy)?: )?(.+)");

    /** Ngày giờ (cùng ngày thì chỉ giờ), gọi bằng cách nào, và kết quả. */
    public final String when, how, result;
    public final End end;

    private Brief(String when, String how, String line) {
        this.when = when;
        this.how = how;
        if (line.startsWith("Gemini hiện")) {
            result = "Gemini hiện";
            end = End.GOOD;
        } else if (line.contains("Gemini không hiện")) {
            result = "Gemini không hiện";
            end = End.BAD;
        } else if (line.startsWith("máy không nhận lệnh")) {
            result = "máy không nhận lệnh";
            end = End.BAD;
        } else if (line.startsWith("không gọi, trợ lý mặc định")) {
            result = "chưa chọn Google";
            end = End.BAD;
        } else {
            result = line.startsWith("có màn hình khác đang che") ? "đang có màn hình che" : line.startsWith("bị huỷ") ? "đã huỷ"
                    : line.startsWith("đã gọi") ? "đã gọi, không rõ có hiện không" : line.split("[,(]")[0].trim();
            end = End.UNSURE;
        }
    }

    /**
     * @param log   các dòng của sổ, mới nhất ở trên
     * @param today hôm nay, dạng "16/03"
     * @param max   lấy nhiều nhất mấy lần
     */
    public static List<Brief> of(String log, String today, int max) {
        List<Brief> out = new ArrayList<>();
        for (String line : log.split("\n")) {
            Matcher m = LINE.matcher(line);
            if (out.size() == max || !m.matches()) continue;
            out.add(new Brief((m.group(1).equals(today) ? "" : m.group(1) + " ") + m.group(2),
                    m.group(3) == null ? "Bấm gọi" : m.group(4) == null ? "Giọng nói" : "Giọng nói, lúc khóa máy", m.group(5)));
        }
        return out;
    }
}
