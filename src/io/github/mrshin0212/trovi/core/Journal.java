package io.github.mrshin0212.trovi.core;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Sổ vài dòng, mới nhất ở trên, mỗi dòng là "giờ  nội dung". Trùng với dòng trên cùng thì đếm số lần thay vì thêm dòng. */
public final class Journal {
    private static final Pattern TOP = Pattern.compile("^\\S+(?: \\S+)*?  (.*?)(?: \\((\\d+) lần\\))?$");

    private static final Pattern STAMPED = Pattern.compile("^(\\d\\d)/(\\d\\d) (\\d\\d):(\\d\\d):(\\d\\d)\\.(\\d{3})  ");
    /** Độ dài của phần giờ, gồm cả hai dấu cách sau nó. */
    private static final int STAMP = "16/03 21:15:58.250  ".length();

    private Journal() { }

    public static String add(String old, String stamp, String line, int max) {
        String[] lines = old.isEmpty() ? new String[0] : old.split("\n");
        int skip = 0;
        String count = "";
        if (lines.length > 0) {
            Matcher m = TOP.matcher(lines[0]);
            if (m.matches() && m.group(1).equals(line)) {
                skip = 1;
                count = " (" + (m.group(2) == null ? 2 : Integer.parseInt(m.group(2)) + 1) + " lần)";
            }
        }
        StringBuilder out = new StringBuilder(stamp).append("  ").append(line).append(count);
        for (int i = skip; i < lines.length && i < max - 1 + skip; i++) out.append('\n').append(lines[i]);
        return out.toString();
    }

    /**
     * Gộp các việc sát nhau vào một dòng cho đoạn chẩn đoán đỡ dài: trong dòng thì cũ trước mới sau, việc sau chỉ ghi nó cách việc đầu mấy
     * giây. Không mất chữ nào.
     *
     * @param gapMs cách việc liền trước chưa tới chừng này thì vào chung dòng
     * @param max   nhiều nhất mấy dòng; cũ hơn thì chỉ nói đã bỏ mấy việc
     */
    public static String grouped(String log, long gapMs, int max) {
        String[] lines = log.split("\n");
        StringBuilder out = new StringBuilder();
        int from = 0;
        for (int group = 0; from < lines.length && group < max; group++) {
            int to = from;
            while (to + 1 < lines.length && near(time(lines[to + 1]), time(lines[to]), gapMs)) to++;
            if (group > 0) out.append('\n');
            out.append(lines[to]);
            for (int i = to - 1; i >= from; i--) {
                long after = time(lines[i]) - time(lines[to]);
                out.append("; +").append(after / 1000).append(',').append(after % 1000 / 100).append(after % 100 / 10)
                        .append(' ').append(lines[i].substring(STAMP));
            }
            from = to + 1;
        }
        if (from < lines.length) out.append("\n(bỏ bớt ").append(lines.length - from).append(" việc cũ hơn)");
        return out.toString();
    }

    private static boolean near(long before, long after, long gapMs) {
        return before >= 0 && after >= before && after - before < gapMs;
    }

    /** Mấy mili giây kể từ đầu năm, -1 nếu dòng không bắt đầu bằng giờ. Coi tháng nào cũng 31 ngày; qua tháng mới thì chỉ là không gộp. */
    private static long time(String line) {
        Matcher m = STAMPED.matcher(line);
        if (!m.find()) return -1;
        long t = 0;
        int[] units = {0, 31, 24, 60, 60, 1000};
        int[] parts = {2, 1, 3, 4, 5, 6};
        for (int i = 0; i < parts.length; i++) t = t * units[i] + Integer.parseInt(m.group(parts[i])) - (i < 2 ? 1 : 0);
        return t;
    }
}
