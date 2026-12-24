package com.aurenor.los.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Date helpers shared across the application.
 */
public final class DateUtil {

    /** ISO-style date used in notices and extracts. Created once for performance. */
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    private DateUtil() {
    }

    public static String format(Date date) {
        if (date == null) {
            return null;
        }
        return DATE_FORMAT.format(date);
    }

    public static Date parse(String value) {
        if (value == null || value.trim().length() == 0) {
            return null;
        }
        try {
            return DATE_FORMAT.parse(value.trim());
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date: " + value, e);
        }
    }

    /** First payment is due one month after the decision date. */
    public static Date firstPaymentDate(Date decisionDate) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(decisionDate);
        calendar.add(Calendar.MONTH, 1);
        return calendar.getTime();
    }

    /** Adverse action notices must be sent within 30 days of the decision (Reg B). */
    public static Date noticeDeadline(Date decisionDate) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(decisionDate);
        calendar.add(Calendar.DAY_OF_MONTH, 30);
        return calendar.getTime();
    }
}
