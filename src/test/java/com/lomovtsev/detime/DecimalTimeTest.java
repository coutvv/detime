package com.lomovtsev.detime;

import org.junit.Assert;
import org.junit.Test;
import com.lomovtsev.detime.temporal.DecimalChronoUnit;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;

public class DecimalTimeTest {

    @Test
    public void milestones() {
        Assert.assertEquals(LocalTime.MIDNIGHT, DecimalTime.MIDNIGHT.toLocalTime());
        Assert.assertEquals("00:00:00", DecimalTime.MIDNIGHT.toString());
        Assert.assertEquals(LocalTime.NOON, DecimalTime.NOON.toLocalTime());
        Assert.assertEquals(DecimalTime.of(5, 0, 0), DecimalTime.NOON);
        Assert.assertEquals("05:00:00", DecimalTime.NOON.toString());
        Assert.assertEquals(LocalTime.of(2, 24), DecimalTime.of(1, 0, 0).toLocalTime());
        Assert.assertEquals(LocalTime.of(0, 0, 0, 864_000_000),
                DecimalTime.of(0, 0, 1).toLocalTime());
        Assert.assertEquals(LocalTime.of(23, 59, 59, 136_000_000),
                DecimalTime.of(9, 99, 99).toLocalTime());
        Assert.assertEquals(DecimalTime.of(9, 99, 99), DecimalTime.ofSecondOfDay(99999));
        Assert.assertEquals(99_999, DecimalTime.of(9, 99, 99).getSecondOfDay());
    }

    @Test
    public void accessorsAndConversion() {
        DecimalTime time = DecimalTime.of(3, 86, 0);
        Assert.assertEquals(LocalTime.of(9, 15, 50, 400_000_000), time.toLocalTime());
        Assert.assertEquals(3, time.getHour());
        Assert.assertEquals(86, time.getMinute());
        Assert.assertEquals(0, time.getSecond());
        Assert.assertEquals(38600, time.getSecondOfDay());
        Assert.assertEquals(0, time.getNanoOfSecond());

        LocalTime local = LocalTime.of(12, 34, 56, 789_123_456);
        DecimalTime converted = DecimalTime.from(local);
        Assert.assertEquals(local, converted.toLocalTime());
        Assert.assertEquals(local.toNanoOfDay(), converted.getNanoOfDay());

        DecimalTime noon = DecimalTime.from(LocalTime.of(12, 0));
        Assert.assertEquals(DecimalTime.NOON, noon);
        Assert.assertEquals(5, noon.getHour());
        Assert.assertEquals(0, noon.getMinute());
        Assert.assertEquals(0, noon.getSecond());
        Assert.assertEquals(50_000, noon.getSecondOfDay());
    }

    @Test
    public void fractionalDecimalSeconds() {
        DecimalTime halfSecond = DecimalTime.of(5, 76, 78, 432_000_000);
        Assert.assertEquals("05:76:78.5", halfSecond.toString());
        Assert.assertEquals(432_000_000, halfSecond.getNanoOfSecond());
        Assert.assertEquals(halfSecond, DecimalTime.parse("05:76:78.5"));

        DecimalTime parsed = DecimalTime.parse("05:76:78.123");
        Assert.assertEquals(78, parsed.getSecond());
        Assert.assertEquals(106_272_000, parsed.getNanoOfSecond());
        Assert.assertEquals("05:76:78.123", parsed.toString());
    }

    @Test
    public void adjustments() {
        DecimalTime time = DecimalTime.of(5, 76, 78);
        Assert.assertEquals(DecimalTime.of(2, 76, 78), time.withHour(2));
        Assert.assertEquals(DecimalTime.of(5, 3, 78), time.withMinute(3));
        Assert.assertEquals(DecimalTime.of(5, 76, 4), time.withSecond(4));
        Assert.assertEquals(DecimalTime.of(1, 2, 3), time.withSecondOfDay(10203));
        Assert.assertEquals(DecimalTime.of(5, 76, 78, 432_000_000),
                time.withNanoOfSecond(432_000_000));

        DecimalTime withNanos = time.withNanoOfSecond(432_000_000);
        Assert.assertEquals(DecimalTime.of(1, 2, 3, 432_000_000),
                withNanos.withSecondOfDay(10203));
    }

    @Test
    public void arithmetic() {
        Assert.assertEquals(DecimalTime.of(0, 0, 1),
                DecimalTime.MIDNIGHT.plusNanos(864_000_000L));
        Assert.assertEquals(DecimalTime.of(9, 99, 99),
                DecimalTime.MIDNIGHT.minusDecimalSeconds(1));
        Assert.assertEquals(DecimalTime.of(1, 0, 0),
                DecimalTime.MIDNIGHT.plusDecimalMinutes(100));
        Assert.assertEquals(DecimalTime.of(0, 0, 0),
                DecimalTime.of(5, 0, 0).plusDecimalHours(5));
        Assert.assertEquals(DecimalTime.of(5, 0, 0),
                DecimalTime.of(0, 0, 0).minusDecimalHours(5));
        Assert.assertEquals(DecimalTime.of(9, 99, 99),
                DecimalTime.MIDNIGHT.plusDecimalSeconds(99_999));
        Assert.assertEquals(DecimalTime.of(1, 0, 0),
                DecimalTime.of(0, 0, 0).plus(1, DecimalChronoUnit.HOUR));

        Assert.assertEquals(1, DecimalTime.of(0, 0, 0)
                .until(DecimalTime.of(1, 0, 0), DecimalChronoUnit.HOUR));
        Assert.assertEquals(100, DecimalTime.of(0, 0, 0)
                .until(DecimalTime.of(1, 0, 0), DecimalChronoUnit.MINUTE));
        Assert.assertEquals(10_000, DecimalTime.of(0, 0, 0)
                .until(DecimalTime.of(1, 0, 0), DecimalChronoUnit.SECOND));
        Assert.assertEquals(-1, DecimalTime.of(1, 0, 0)
                .until(DecimalTime.of(0, 0, 0), DecimalChronoUnit.HOUR));
        Assert.assertEquals(0, DecimalTime.of(0, 0, 0)
                .until(DecimalTime.of(0, 0, 1), DecimalChronoUnit.HOUR));
    }

    @Test
    public void invalidValues() {
        assertThrows(() -> DecimalTime.of(10, 0, 0));
        assertThrows(() -> DecimalTime.of(-1, 0, 0));
        assertThrows(() -> DecimalTime.of(0, 100, 0));
        assertThrows(() -> DecimalTime.of(0, 0, 100));
        assertThrows(() -> DecimalTime.of(0, 0, 0, -1));
        assertThrows(() -> DecimalTime.of(0, 0, 0, 864_000_000));
        assertThrows(() -> DecimalTime.ofSecondOfDay(-1));
        assertThrows(() -> DecimalTime.ofSecondOfDay(100_000));
        assertThrows(() -> DecimalTime.ofNanoOfDay(-1));
        assertThrows(() -> DecimalTime.ofNanoOfDay(86_400_000_000_000L));
        assertThrows(() -> DecimalTime.MIDNIGHT.withHour(10));
        assertThrows(() -> DecimalTime.MIDNIGHT.withMinute(100));
        assertThrows(() -> DecimalTime.MIDNIGHT.withSecond(100));
        assertThrows(() -> DecimalTime.MIDNIGHT.withNanoOfSecond(864_000_000));
    }

    @Test
    public void comparisonAndNow() {
        Assert.assertTrue(DecimalTime.MIDNIGHT.isBefore(DecimalTime.NOON));
        Assert.assertTrue(DecimalTime.NOON.isAfter(DecimalTime.MIDNIGHT));
        Assert.assertTrue(DecimalTime.NOON.isEqual(DecimalTime.of(5, 0, 0)));
        Assert.assertEquals(-1, DecimalTime.MIDNIGHT.compareTo(DecimalTime.NOON));
        Assert.assertEquals(DecimalTime.NOON.hashCode(), DecimalTime.of(5, 0, 0).hashCode());
        Assert.assertNotEquals(DecimalTime.MIDNIGHT, DecimalTime.NOON);

        Clock fixed = Clock.fixed(Instant.parse("2020-01-01T12:00:00Z"), ZoneOffset.UTC);
        Assert.assertEquals(DecimalTime.NOON, DecimalTime.now(fixed));
    }

    private static void assertThrows(Runnable action) {
        try {
            action.run();
            Assert.fail("Expected DateTimeException");
        } catch (DateTimeException expected) {
            // expected
        }
    }
}
