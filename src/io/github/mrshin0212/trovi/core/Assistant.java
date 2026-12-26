package io.github.mrshin0212.trovi.core;

/** Trợ lý mặc định của máy đang là ai, đọc từ hai dòng cài đặt "voice_interaction_service" và "assistant". */
public final class Assistant {
    public enum Kind {
        GOOGLE,
        /** Đã chọn Google nhưng dịch vụ trống: hay gặp trên máy vivo sau khi khởi động lại. */
        GOOGLE_NOT_RUNNING,
        NONE, OTHER,
        /** Máy không cho app đọc cài đặt này. */
        UNREADABLE
    }

    public static final String GOOGLE_PKG = "com.google.android.googlequicksearchbox";

    public final Kind kind;
    /** Tên gói của trợ lý, chuỗi rỗng nếu không có. */
    public final String pkg;

    private Assistant(Kind kind, String pkg) {
        this.kind = kind;
        this.pkg = pkg;
    }

    /** Dịch vụ thoại là thứ hệ thống thật sự gọi, nên nó được xét trước dòng "assistant". */
    public static Assistant read(String service, String assistant, boolean readable) {
        if (!readable) return new Assistant(Kind.UNREADABLE, "");
        String svc = pkgOf(service), chosen = pkgOf(assistant);
        if (svc.equals(GOOGLE_PKG)) return new Assistant(Kind.GOOGLE, svc);
        if (!svc.isEmpty()) return new Assistant(Kind.OTHER, svc);
        if (chosen.equals(GOOGLE_PKG)) return new Assistant(Kind.GOOGLE_NOT_RUNNING, chosen);
        if (!chosen.isEmpty()) return new Assistant(Kind.OTHER, chosen);
        return new Assistant(Kind.NONE, "");
    }

    /** Chỉ dừng khi biết chắc sẽ gọi nhầm người; không đọc được thì cứ gọi. */
    public boolean worthCalling() {
        return kind != Kind.NONE && kind != Kind.OTHER;
    }

    private static String pkgOf(String component) {
        if (component == null) return "";
        int slash = component.indexOf('/');
        return slash < 0 ? component : component.substring(0, slash);
    }
}
