package com.mcsrelobot.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeUtilTest {

    @Test
    void formatsMinutesAndSeconds() {
        assertEquals("13:20", TimeUtil.formatTime(800_000L));
        assertEquals("6:08", TimeUtil.formatTime(368_221L));
        assertEquals("0:00", TimeUtil.formatTime(0L));
    }

    @Test
    void formatsHoursWhenNeeded() {
        assertEquals("1:03:20", TimeUtil.formatTime(3_800_000L));
    }

    @Test
    void nullBecomesNa() {
        assertEquals("N/A", TimeUtil.formatTime(null));
        assertEquals("N/A", TimeUtil.formatTimeWithTenths(null));
    }

    @Test
    void formatsTenthsForAverages() {
        assertEquals("18:58.0", TimeUtil.formatTimeWithTenths(1_138_000L));
        assertEquals("18:58.7", TimeUtil.formatTimeWithTenths(1_138_750L));
    }

    @Test
    void formatsPercentages() {
        assertEquals("52.9", TimeUtil.formatPercent(146 * 100.0 / 276));
        assertEquals("0.0", TimeUtil.formatPercent(0));
        assertEquals("4.9", TimeUtil.formatPercent(15 * 100.0 / 308));
    }
}
