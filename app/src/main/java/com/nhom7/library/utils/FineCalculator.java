package com.nhom7.library.utils;

import java.text.NumberFormat;
import java.util.Locale;

/** Tính tiền phạt trả sách trễ. */
public final class FineCalculator {
    private FineCalculator() {
    }

    /** Số ngày trễ hạn khi trả vào thời điểm returnDate. */
    public static long lateDays(long dueDate, long returnDate) {
        if (dueDate <= 0) return 0;
        return DateUtils.daysBetween(dueDate, returnDate);
    }

    public static long calculateFine(long dueDate, long returnDate) {
        return lateDays(dueDate, returnDate) * Constants.FINE_PER_DAY;
    }

    /** 15000 -> "15.000 đ" */
    public static String formatMoney(long amount) {
        return NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(amount) + " đ";
    }
}
