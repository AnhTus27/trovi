package io.github.mrshin0212.trovi.core;

import java.util.Arrays;
import java.util.Collection;
import java.util.TreeSet;

/**
 * Một lần có app mở micro, gồm đúng những gì Android cho app khác biết: kiểu mở (nguồn thu/tần số/số kênh), app trợ lý nào đang
 * được dùng micro lúc đó, và tiếng báo vừa kêu ngay trước. Android không nói app nào mở.
 */
public final class MicOpen {
    private final String how, sound;
    private final TreeSet<String> who;

    /** @param sound tiếng báo ngay trước, chuỗi rỗng nếu không có. */
    public MicOpen(String how, Collection<String> who, String sound) {
        this.how = how;
        this.who = new TreeSet<>(who);
        this.sound = sound;
    }

    /** Chuỗi để cất và để ghi sổ: kiểu@app@app|tiếng. */
    public String save() {
        StringBuilder s = new StringBuilder(how);
        for (String pkg : who) s.append('@').append(pkg);
        return s.append('|').append(sound).toString();
    }

    /** Đọc lại chuỗi đã cất, null nếu chưa cất gì. */
    public static MicOpen saved(String s) {
        if (s.isEmpty()) return null;
        int bar = s.indexOf('|');
        String[] left = s.substring(0, bar).split("@");
        return new MicOpen(left[0], Arrays.asList(left).subList(1, left.length), s.substring(bar + 1));
    }

    /** Lần mở này có đúng dấu hiệu đã học không. */
    public boolean fits(MicOpen learned) {
        return how.equals(learned.how) && who.containsAll(learned.who) && (learned.sound.isEmpty() || sound.equals(learned.sound));
    }

    /** Chắc chắn là trợ lý, không phải Gemini: khớp dấu hiệu đã học, và dấu hiệu đó gọi đích danh trợ lý. */
    public boolean surely(MicOpen learned) {
        return learned.named() && fits(learned);
    }

    /**
     * Đúng kiểu mở của trợ lý mà máy không nêu tên nó. Gemini cũng mở kiểu đó thì không dám ngờ là trợ lý.
     *
     * @param gemini kiểu mở micro của Gemini
     */
    public boolean nameless(MicOpen learned, MicOpen gemini) {
        return how.equals(learned.how) && !how.equals(gemini.how) && !who.containsAll(learned.who);
    }

    /** Có bằng chứng khác rằng đây là trợ lý: điền tên nó vào. */
    public MicOpen vouched(MicOpen learned) {
        TreeSet<String> all = new TreeSet<>(who);
        all.addAll(learned.who);
        return new MicOpen(how, all, sound);
    }

    /** Dấu hiệu đã học này có làm ta nhầm Gemini với trợ lý không. Có tên trợ lý thì không nhầm được. */
    public boolean clash(MicOpen gemini) {
        return !named() && gemini.fits(this);
    }

    /** Phần giống nhau của hai lần mở, null nếu khác kiểu. */
    public MicOpen common(MicOpen other) {
        if (!how.equals(other.how)) return null;
        TreeSet<String> both = new TreeSet<>(who);
        both.retainAll(other.who);
        return new MicOpen(how, both, sound.equals(other.sound) ? sound : "");
    }

    /** Bỏ những app lúc nào cũng được dùng micro: tên chúng không nói lên điều gì. */
    public MicOpen without(Collection<String> always) {
        TreeSet<String> rest = new TreeSet<>(who);
        rest.removeAll(always);
        return new MicOpen(how, rest, sound);
    }

    /** Biết đích danh trợ lý rồi thì khỏi xét tiếng báo: có lúc nó không kêu. */
    MicOpen withoutSound() {
        return new MicOpen(how, who, "");
    }

    /** Phải nghe thấy tiếng báo mới nhận ra được. */
    public boolean needsSound() {
        return !sound.isEmpty();
    }

    /** Biết đích danh trợ lý. */
    boolean named() {
        return !who.isEmpty();
    }
}
