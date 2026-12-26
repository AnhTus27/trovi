package io.github.mrshin0212.trovi.core;

/**
 * Khung của trợ lý vivo hiện lên hay tắt đi, biết được nhờ chuông đánh thức. Có lúc trợ lý mở micro mà máy không nêu tên nó (đo
 * trên X200 Pro lúc khoá máy); khi đó khung vừa hiện lên là bằng chứng thay cho cái tên.
 */
public final class Frame {
    /** Khung hiện và micro mở cách nhau không quá chừng này thì là cùng một lần gọi. Trên máy thật chưa tới 0,7 giây. */
    public static final long NEAR = 3000;
    private static final long NEVER = Long.MIN_VALUE / 2;

    private long shownAt = NEVER, doubtAt = NEVER;
    private int doubt;

    /** @param value cài đặt của vivo: số khác 0 là khung đang hiện */
    public void bell(String value, long now) {
        shownAt = value != null && value.matches("[1-9][0-9]*") ? now : NEVER;
    }

    /** Khung vừa hiện lên. */
    public boolean fresh(long now) {
        return now - shownAt <= NEAR;
    }

    /** Có lần mở micro đúng kiểu trợ lý mà thiếu tên, khung thì chưa thấy hiện: nhớ lại chờ chuông. */
    public void doubt(int session, long now) {
        doubt = session;
        doubtAt = now;
    }

    /** Chuông vừa kêu: lần mở micro nào phải xét lại, null là không có. */
    public Integer again(long now) {
        return fresh(now) && now - doubtAt <= NEAR ? doubt : null;
    }
}
