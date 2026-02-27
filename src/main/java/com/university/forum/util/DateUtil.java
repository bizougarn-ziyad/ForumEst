package com.university.forum.util;

import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

/**
 * Date formatting helper used by JSP pages.
 */
public final class DateUtil {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DateUtil() {
    }

    public static String format(Timestamp timestamp) {
        if (timestamp == null) {
            return "-";
        }
        return FORMATTER.format(timestamp.toLocalDateTime());
    }
}
