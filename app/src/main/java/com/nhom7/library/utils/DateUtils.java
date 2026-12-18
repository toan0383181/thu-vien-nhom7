package com.nhom7.library.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class DateUtils {
    private DateUtils() {
    }

    public static final long DAY_MILLIS = TimeUnit.DAYS.toMillis(1);

    /** Định dạng dd/MM/yyyy. Trả về "--" nếu chưa có ngày (0). */
    public static String format(long millis) {
        if (millis <= 0) return "--";
        return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date(millis));
    }

    public static long addDays(long millis, int days) {
        return millis + days * DAY_MILLIS;
    }

    /** Số ngày (làm tròn lên) từ from đến to. Âm hoặc 0 nếu to <= from. */
    public static long daysBetween(long from, long to) {
        long diff = to - from;
        if (diff <= 0) return 0;
        return (diff + DAY_MILLIS - 1) / DAY_MILLIS;
    }
}
