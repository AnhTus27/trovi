package io.github.mrshin0212.trovi.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Nhận ra trợ lý của vivo (蓝心小V, tên cũ Jovi, có máy ghi "Trợ lý ảo BlueLM") trong các app treo thông báo. */
public final class VivoAssistant {
    /** Hai gói đã biết: phần nghe và ra lệnh, và phần trò chuyện. Gộp làm một từ OriginOS 5 nên không chắc gói nào treo thông báo. */
    public static final List<String> PACKAGES = Collections.unmodifiableList(Arrays.asList("com.vivo.agent", "com.vivo.ai.copilot"));

    private VivoAssistant() { }

    /** @param label tên app, null nếu không đọc được */
    public static boolean is(String pkg, String label) {
        if (PACKAGES.contains(pkg)) return true;
        return pkg.startsWith("com.vivo.") && label != null
                && (label.contains("BlueLM") || label.contains("小V") || label.contains("蓝心"));
    }
}
