package com.nhom7.library.utils;

import java.text.Normalizer;
import java.util.Locale;

public final class StringUtils {
    private StringUtils() {
    }

    /** Bỏ dấu tiếng Việt và chuyển về chữ thường, để tìm "de men" vẫn ra "Dế Mèn". */
    public static String normalize(String input) {
        if (input == null) return "";
        String s = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replace('Đ', 'D');
        return s.toLowerCase(Locale.ROOT).trim();
    }

    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
