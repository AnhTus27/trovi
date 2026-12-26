package io.github.mrshin0212.trovi.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Học cách trợ lý mở micro từ những lần gọi thử trên màn hình "Gọi bằng giọng nói". Hai lần gọi thử liền nhau giống nhau thì coi là
 * biết.
 */
public final class MicLesson {
    /** Các lần mở micro trong chừng này là của cùng một lần gọi thử. */
    public static final long CALL = 2500;

    private List<MicOpen> before = new ArrayList<>(), current = new ArrayList<>();
    /** Tên những lần mở micro đã tính vào một lần gọi thử mà chưa hết: chúng là của trợ lý. */
    private final Set<String> open = new HashSet<>();
    private int tries;
    private long overAt = Long.MIN_VALUE / 2;

    /** Một lần mở micro vừa hết. */
    public void closed(String key, long now) {
        if (open.remove(key)) overAt = now;
    }

    /**
     * Trợ lý vừa tắt mà micro mở lại ngay thì không phải là gọi thử lần nữa: máy chỉ bật lại bộ nghe câu gọi.
     *
     * @return true nếu một lần gọi thử vừa bắt đầu: CALL mili giây nữa thì gọi finish()
     */
    public boolean opened(String key, MicOpen o, long now) {
        if (current.isEmpty() && now - overAt < Summons.QUIET) return false;
        open.add(key);
        current.add(o);
        return current.size() == 1;
    }

    /**
     * Hết một lần gọi thử.
     *
     * @param always những app trợ lý được dùng micro cả lúc không làm gì
     * @return dấu hiệu học được, null nếu chưa đủ
     */
    public MicOpen finish(Collection<String> always) {
        MicOpen found = null;
        for (MicOpen o : current) {
            for (MicOpen b : before) {
                MicOpen same = o.common(b);
                if (same == null) continue;
                same = same.without(always);
                // Lần mở sau cùng là lúc trợ lý đã hiện và bắt đầu nghe; nhưng lần nào biết đích danh nó thì hơn.
                if (found == null || same.named() || !found.named()) found = same;
            }
        }
        before = current;
        current = new ArrayList<>();
        tries = found == null ? tries + 1 : 0;
        return found == null || !found.named() ? found : found.withoutSound();
    }

    /** Đã gọi thử mấy lần mà chưa học được. */
    public int tries() {
        return tries;
    }
}
