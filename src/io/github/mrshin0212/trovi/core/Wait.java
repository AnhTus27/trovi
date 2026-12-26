package io.github.mrshin0212.trovi.core;

/**
 * Trợ lý của vivo hiện lên rồi thì đợi bao lâu mới mở Gemini. Mở sớm quá thì Gemini nghe nhầm tiếng chào của trợ lý kia,
 * hoặc bị nó hiện đè lên.
 */
public enum Wait {
    SHORT(300, "0,3 giây"), NORMAL(1000, "1 giây"), LONG(2000, "2 giây"), LONGEST(3000, "3 giây");

    public final int ms;
    public final String label;

    Wait(int ms, String label) {
        this.ms = ms;
        this.label = label;
    }

    /** Mức đã lưu; chưa lưu hoặc số lạ thì 1 giây. */
    public static Wait saved(int ms) {
        for (Wait w : values()) if (w.ms == ms) return w;
        return NORMAL;
    }
}
