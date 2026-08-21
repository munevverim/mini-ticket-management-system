package com.essa.ticket_management.shared.util;

public final class TextUtils {
    private TextUtils() {}

    public static String trim(String value, int maxLength) {
        return value == null || value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
