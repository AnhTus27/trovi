package io.github.mrshin0212.trovi.core;

/**
 * Con số gửi kèm khi gọi trợ lý (khoá "invocation_type"). App Google nhìn số này để chọn mở Gemini ra nghe hay mở ô gõ chữ.
 * Với app Google 17.85: số 2 luôn bật micro; số 7 và số 10 luôn mở bàn phím; số 1, 5
 * và 6 có bật micro hay không là do Google bật từ xa cho từng máy; số 3, 8 và 9 dẫn sang thứ khác. Sau này Google đổi ý với
 * số 2 thì vẫn còn ba số kia để thử ngay trên máy, khỏi phải cài bản mới.
 */
public enum CallType {
    SQUEEZE(2, "bóp máy"),
    POWER(6, "giữ nút nguồn"),
    SWIPE(1, "vuốt góc"),
    HOME(5, "giữ nút Home");

    public final int number;
    private final String label;

    CallType(int number, String label) {
        this.number = number;
        this.label = label;
    }

    /** Cách đã lưu; chưa lưu hoặc số lạ thì dùng cách đầu. */
    public static CallType saved(int number) {
        for (CallType t : values()) if (t.number == number) return t;
        return SQUEEZE;
    }

    /** Cách kế tiếp, hết thì quay về cách đầu. */
    public CallType next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String describe() {
        return (ordinal() + 1) + "/" + values().length + ", " + label + " (số " + number + ")";
    }
}
