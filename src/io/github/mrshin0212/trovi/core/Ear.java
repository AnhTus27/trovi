package io.github.mrshin0212.trovi.core;

import java.util.Collection;

/** Ghép tiếng báo với lần mở micro ngay sau nó. */
public final class Ear {
    public static final long BEFORE = 2000;

    private String sound = "";
    private long soundAt;

    /** Có app vừa phát tiếng loại này. */
    public void sound(String kind, long now) {
        sound = kind;
        soundAt = now;
    }

    public MicOpen opened(String how, Collection<String> who, long now) {
        return new MicOpen(how, who, now - soundAt <= BEFORE ? sound : "");
    }
}
