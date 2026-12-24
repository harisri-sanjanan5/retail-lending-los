package com.aurenor.los.util;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class DateUtilTest {

    @Test
    public void formatsAndParsesIsoDates() {
        Date date = DateUtil.parse("2026-12-21");
        assertEquals("2026-12-21", DateUtil.format(date));
    }

    @Test
    public void nullAndBlankAreNull() {
        assertNull(DateUtil.format(null));
        assertNull(DateUtil.parse("  "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidDateIsRejected() {
        DateUtil.parse("21/12/2026");
    }

    @Test
    public void firstPaymentIsOneMonthLater() {
        assertEquals("2027-01-21", DateUtil.format(DateUtil.firstPaymentDate(DateUtil.parse("2026-12-21"))));
    }

    @Test
    public void adverseActionNoticeDueWithinThirtyDays() {
        assertEquals("2027-01-20", DateUtil.format(DateUtil.noticeDeadline(DateUtil.parse("2026-12-21"))));
    }
}
